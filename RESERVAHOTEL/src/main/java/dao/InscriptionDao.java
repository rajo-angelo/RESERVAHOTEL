package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.Optional;

import config.ConnexionBd;

public class InscriptionDao {
    public record Verification(String statut, String codeHash, Timestamp expiration,
            int tentatives, Timestamp dernierEnvoi) {}

/** Lit l'état de vérification d'un compte à partir de son email (vide si le compte n'existe pas). */
	public Optional<Verification> lireVerification(String email) throws SQLException {
		String sql = "SELECT statut, code_verification, code_expiration, tentatives, dernier_envoi "
		+ "FROM utilisateurs WHERE email = ?";
		try (Connection cn = ConnexionBd.getConnection(); PreparedStatement ps = cn.prepareStatement(sql)) {
			ps.setString(1, email);                          // le ? est remplacé en toute sécurité (anti injection SQL)
			try (ResultSet rs = ps.executeQuery()) {
			if (!rs.next()) {
			 return Optional.empty();                 // aucun compte avec cet email
			}
			return Optional.of(new Verification(
			     rs.getString("statut"),
			     rs.getString("code_verification"),
			     rs.getTimestamp("code_expiration"),
			     rs.getInt("tentatives"),
			     rs.getTimestamp("dernier_envoi")));
			}
		}
	}

/** Crée le compte (rôle client, statut non_verifiee) et renvoie son id. */
	public int creer(String nom, String email, String hashMotDePasse, String hashCode,
	  Timestamp expiration, Timestamp envoi) throws SQLException {
	String sql = "INSERT INTO utilisateurs "
	+ "(nom, email, mot_de_passe, role, statut, code_verification, code_expiration, tentatives, dernier_envoi) "
	+ "VALUES (?, ?, ?, 'client', 'non_verifiee', ?, ?, 0, ?)";
	try (Connection cn = ConnexionBd.getConnection();
		PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
			ps.setString(1, nom);
			ps.setString(2, email);
			ps.setString(3, hashMotDePasse);
			ps.setString(4, hashCode);
			ps.setTimestamp(5, expiration);
			ps.setTimestamp(6, envoi);
			ps.executeUpdate();
			try (ResultSet cles = ps.getGeneratedKeys()) {   // récupère l'id auto-incrémenté
				cles.next();
				return cles.getInt(1);
			}
		}
	}

/** Ajoute 1 au compteur d'essais ratés. */
public void incrementerTentatives(String email) throws SQLException {
String sql = "UPDATE utilisateurs SET tentatives = tentatives + 1 WHERE email = ?";
try (Connection cn = ConnexionBd.getConnection(); PreparedStatement ps = cn.prepareStatement(sql)) {
ps.setString(1, email);
ps.executeUpdate();
}
}

	/** Enregistre un nouveau code : remet les essais à 0 et mémorise l'heure d'envoi. */
	public void enregistrerNouveauCode(String email, String hashCode, Timestamp expiration, Timestamp envoi) throws SQLException {
		String sql = "UPDATE utilisateurs SET code_verification = ?, code_expiration = ?, "
		+ "tentatives = 0, dernier_envoi = ? WHERE email = ? AND statut = 'non_verifiee'";
		try (Connection cn = ConnexionBd.getConnection(); PreparedStatement ps = cn.prepareStatement(sql)) {
			ps.setString(1, hashCode);
			ps.setTimestamp(2, expiration);
			ps.setTimestamp(3, envoi);
			ps.setString(4, email);
			ps.executeUpdate();
		}
	}

/** Active le compte et efface toute trace du code (usage unique). */
	public void activer(String email) throws SQLException {
		String sql = "UPDATE utilisateurs SET statut = 'verifiee', code_verification = NULL, "
		+ "code_expiration = NULL, tentatives = 0 WHERE email = ?";
		try (Connection cn = ConnexionBd.getConnection(); PreparedStatement ps = cn.prepareStatement(sql)) {
			ps.setString(1, email);
			ps.executeUpdate();
		}
	}

/** Supprime un compte (utilisé si l'envoi de l'email a échoué juste après la création). */
	public void supprimer(int id) throws SQLException {
		String sql = "DELETE FROM utilisateurs WHERE id = ?";
		try (Connection cn = ConnexionBd.getConnection(); PreparedStatement ps = cn.prepareStatement(sql)) {
		ps.setInt(1, id);
		ps.executeUpdate();
		}
	}
}
