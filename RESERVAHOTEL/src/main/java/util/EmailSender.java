package util;

import java.util.Properties;

import jakarta.mail.Authenticator;
import jakarta.mail.MessagingException;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.Message;
import jakarta.mail.Transport;

public class EmailSender {

    public static void envoyer(String destinataire, String sujet, String texte)
            throws MessagingException {
 
        // --- 1. Lecture de la configuration (jamais de mot de passe dans le code) ---
        final String host = Config.get("SMTP_HOST", "");          // ex : sandbox.smtp.mailtrap.io ou smtp.gmail.com
        final String port = Config.get("SMTP_PORT", "587");       // 587 (ou 2525 pour Mailtrap)
        final String user = Config.get("SMTP_USER", "");          // identifiant SMTP
        final String pass = Config.get("SMTP_PASS", "");          // mot de passe SMTP / mot de passe d'application
        final String expediteur = Config.get("SMTP_FROM", user);  // adresse qui apparaît comme expéditeur
 
        if (host.isBlank()) {
            throw new MessagingException("SMTP_HOST n'est pas configuré.");
        }
 
        // --- 2. Paramètres de la connexion ---
        Properties p = new Properties();
        p.put("mail.smtp.host", host);                  // adresse du serveur SMTP
        p.put("mail.smtp.port", port);                  // port du serveur
        p.put("mail.smtp.auth", "true");                // le serveur exige un identifiant
        p.put("mail.smtp.starttls.enable", "true");     // chiffre la connexion (STARTTLS)
        p.put("mail.smtp.connectiontimeout", "10000");  // abandonne après 10 s si le serveur ne répond pas
        p.put("mail.smtp.timeout", "10000");            // idem pour la lecture
        p.put("mail.smtp.writetimeout", "10000");       // idem pour l'écriture
 
        // --- 3. Session : paramètres + identifiants ---
        Session session = Session.getInstance(p, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(user, pass);
            }
        });
 
        // --- 4. Construction du message ---
        MimeMessage message = new MimeMessage(session);
        message.setFrom(new InternetAddress(expediteur));                            // de
        message.setRecipients(Message.RecipientType.TO,
                              InternetAddress.parse(destinataire, false));            // à
        message.setSubject(sujet, "UTF-8");                                          // objet (accents OK)
        message.setText(texte, "UTF-8");                                             // corps du message
 
        // --- 5. Envoi ---
        Transport.send(message);
    }
}
