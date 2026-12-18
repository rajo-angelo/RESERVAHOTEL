package service;

import dao.InscriptionDao;
import dao.InscriptionDao.Verification;
import jakarta.mail.MessagingException;
import java.security.SecureRandom;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Optional;
import org.mindrot.jbcrypt.BCrypt;   // <-- adaptez si vous utilisez une autre bibliothèque BCrypt
import util.EmailSender;

/**
 * SERVICE : toutes les RÈGLES de l'inscription avec vérification par email.
 * Il ne connaît ni HTTP, ni SQL : il appelle le DAO et EmailSender.
 * Les erreurs "que l'utilisateur peut comprendre" sont lancées en IllegalArgumentException.
 */
public class InscriptionService {

    // ---- Les règles, modifiables à un seul endroit ----
    private static final int VALIDITE_MINUTES = 10;       // durée de vie d'un code
    private static final int MAX_TENTATIVES = 5;          // essais autorisés par code
    private static final int DELAI_RENVOI_SECONDES = 60;  // attente minimale entre deux envois

    // SecureRandom = générateur imprévisible (Math.random() serait devinable)
    private static final SecureRandom RNG = new SecureRandom();

    private final InscriptionDao dao = new InscriptionDao();

    // =====================================================================
    // 1) INSCRIPTION : crée le compte et envoie le code
    //    Renvoie l'email normalisé (minuscules, sans espaces).
    // =====================================================================
    public String inscrire(String nom, String email, String motDePasse)
            throws SQLException, MessagingException {

        // --- Validation des champs ---
        if (nom == null || nom.isBlank() || nom.length() > 100) {
            throw new IllegalArgumentException("Le nom est obligatoire (100 caractères maximum).");
        }
        email = (email == null) ? "" : email.trim().toLowerCase();       // "  A@Gmail.com " -> "a@gmail.com"
        if (!email.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$") || email.length() > 50) {
            throw new IllegalArgumentException("Adresse email invalide (50 caractères maximum).");
        }
        if (motDePasse == null || motDePasse.length() < 8) {
            throw new IllegalArgumentException("Le mot de passe doit contenir au moins 8 caractères.");
        }
        if (motDePasse.length() > 72) {                                  // limite technique de BCrypt
            throw new IllegalArgumentException("Le mot de passe est trop long (72 caractères maximum).");
        }

        // --- Cet email existe-t-il déjà ? ---
        Optional<Verification> existant = dao.lireVerification(email);
        if (existant.isPresent()) {
            if ("non_verifiee".equals(existant.get().statut())) {
                // Compte créé mais jamais validé : on renvoie un code (avec le délai anti-spam)
                renvoyerCode(email);
                return email;
            }
            throw new IllegalArgumentException("Cet email est déjà utilisé.");
        }

        // --- Création du compte ---
        String code = genererCode();                                     // ex : "048213"
        String hashMdp = BCrypt.hashpw(motDePasse, BCrypt.gensalt(12));  // mot de passe haché, jamais en clair
        Timestamp maintenant = maintenant();
        int id = dao.creer(nom.trim(), email, hashMdp, hacher(code),
                           dans(VALIDITE_MINUTES), maintenant);

        // --- Envoi de l'email. S'il échoue, on supprime le compte pour que l'utilisateur puisse réessayer ---
        try {
            envoyerCode(email, code);
        } catch (MessagingException e) {
            dao.supprimer(id);
            throw e;
        }
        return email;
    }

    // =====================================================================
    // 2) VÉRIFICATION : compare le code saisi et active le compte
    // =====================================================================
    public void verifier(String email, String codeSaisi) throws SQLException {

        Verification v = dao.lireVerification(email)
                .orElseThrow(() -> new IllegalArgumentException("Compte introuvable."));

        if (!"non_verifiee".equals(v.statut())) {
            throw new IllegalArgumentException("Ce compte est déjà vérifié.");
        }
        if (v.tentatives() >= MAX_TENTATIVES) {                          // trop d'essais : on bloque
            throw new IllegalArgumentException("Trop d'essais. Demandez un nouveau code.");
        }
        if (v.codeHash() == null || v.expiration() == null || v.expiration().before(maintenant())) {
            throw new IllegalArgumentException("Le code a expiré. Demandez un nouveau code.");
        }
        if (codeSaisi == null || !codeSaisi.trim().matches("\\d{6}")) {  // 6 chiffres exactement
            throw new IllegalArgumentException("Le code doit contenir 6 chiffres.");
        }

        // BCrypt compare le code saisi avec le hash enregistré
        if (!BCrypt.checkpw(codeSaisi.trim(), v.codeHash())) {
            dao.incrementerTentatives(email);                            // on compte l'échec
            int restants = MAX_TENTATIVES - (v.tentatives() + 1);
            throw new IllegalArgumentException(restants > 0
                    ? "Code incorrect. Il vous reste " + restants + " essai(s)."
                    : "Code incorrect. Trop d'essais : demandez un nouveau code.");
        }

        dao.activer(email);                                              // statut -> verifiee, code effacé
    }

    // =====================================================================
    // 3) RENVOI : génère et envoie un nouveau code (1 par minute maximum)
    // =====================================================================
    public void renvoyerCode(String email) throws SQLException, MessagingException {

        Verification v = dao.lireVerification(email)
                .orElseThrow(() -> new IllegalArgumentException("Compte introuvable."));

        if (!"non_verifiee".equals(v.statut())) {
            throw new IllegalArgumentException("Ce compte est déjà vérifié.");
        }

        // Anti-spam : on refuse si le dernier envoi date de moins de 60 secondes
        if (v.dernierEnvoi() != null) {
            long ecouleSec = (System.currentTimeMillis() - v.dernierEnvoi().getTime()) / 1000;
            if (ecouleSec < DELAI_RENVOI_SECONDES) {
                throw new IllegalArgumentException("Patientez encore "
                        + (DELAI_RENVOI_SECONDES - ecouleSec) + " seconde(s) avant de demander un nouveau code.");
            }
        }

        String code = genererCode();
        dao.enregistrerNouveauCode(email, hacher(code), dans(VALIDITE_MINUTES), maintenant());
        envoyerCode(email, code);
    }

    // =====================================================================
    // Méthodes internes
    // =====================================================================

    /** Code à 6 chiffres, zéros au début conservés : 000042 est possible. */
    private String genererCode() {
        return String.format("%06d", RNG.nextInt(1_000_000));
    }

    /** Hache le code avant stockage : si la base fuit, les codes ne sont pas lisibles. */
    private String hacher(String code) {
        return BCrypt.hashpw(code, BCrypt.gensalt(10));
    }

    private void envoyerCode(String email, String code) throws MessagingException {
        String texte = "Bonjour,\n\n"
                + "Votre code de vérification est : " + code + "\n\n"
                + "Il est valable " + VALIDITE_MINUTES + " minutes.\n"
                + "Si vous n'êtes pas à l'origine de cette inscription, ignorez ce message.\n";
        EmailSender.envoyer(email, "Votre code de vérification", texte);
    }

    private Timestamp maintenant() {
        return new Timestamp(System.currentTimeMillis());
    }

    private Timestamp dans(int minutes) {
        return new Timestamp(System.currentTimeMillis() + minutes * 60_000L);
    }
}