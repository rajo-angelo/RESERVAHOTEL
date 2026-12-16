package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

import config.ConnexionBd;
import exception.ChambreException;
import exception.PhotoException;
import exception.UtilisateurException;
import model.Chambre;
import model.Photo;

public class PhotoDao {

	public ArrayList<Photo> tousPhotos() throws PhotoException, SQLException{
		ArrayList<Photo> liste = new ArrayList<>();
		
		String sql = "SELECT * FROM photos";
		
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				){
			ResultSet res = ps.executeQuery();
			while(res.next()) {
				Photo photo = new Photo();
				photo.setId(res.getInt("id"));
				photo.setChemin(res.getString("chemin"));
				if (res.getInt("id_chambre") == 0 ) {
					photo.setIdHotel(res.getInt("id_hotel"));
				}
				else {
					photo.setIdChambre(res.getInt("id_chambre"));
				}
				photo.setEstPrincipale(res.getBoolean("est_principale"));
				liste.add(photo);
			}
		}		
		return liste;
	}
	
	
	public ArrayList<Photo> photosdeChanbre(int idChambre) throws PhotoException, SQLException{
		ArrayList<Photo> liste = new ArrayList<>();
		
		String sql = "SELECT * FROM photos 	WHERE id_chambre = ?";
		
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				){
			ps.setInt(1,idChambre);
			ResultSet res = ps.executeQuery();
			while(res.next()) {
				Photo photo = new Photo();
				photo.setId(res.getInt("id"));
				photo.setChemin(res.getString("chemin"));
			
				photo.setIdChambre(res.getInt("id_chambre"));
				photo.setEstPrincipale(res.getBoolean("est_principale"));
				liste.add(photo);
			}
		}		
		return liste;
	}
	
	public ArrayList<Photo> photosDeHotel(int idHotel) throws PhotoException, SQLException{
		ArrayList<Photo> liste = new ArrayList<>();
		
		String sql = "SELECT * FROM photos 	WHERE id_hotel = ?";
		
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				){
			ps.setInt(1, idHotel);
			ResultSet res = ps.executeQuery();
			while(res.next()) {
				Photo photo = new Photo();
				photo.setId(res.getInt("id"));
				photo.setChemin(res.getString("chemin"));
				photo.setIdHotel(res.getInt("id_hotel"));
				photo.setEstPrincipale(res.getBoolean("est_principale"));
				liste.add(photo);
			}
		}		
		return liste;
	}
	
	public Photo trouverPhotoHotel(int idPhoto, int idHotel) throws PhotoException, SQLException{
		
		String sql = "SELECT * FROM photos 	WHERE id = ? AND id_hotel = ?";
		
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				){
			ps.setInt(1, idPhoto);
			ps.setInt(2, idHotel);
			ResultSet res = ps.executeQuery();
			while(res.next()) {
				Photo photo = new Photo();
				photo.setId(res.getInt("id"));
				photo.setChemin(res.getString("chemin"));
				photo.setIdHotel(res.getInt("id_hotel"));
				photo.setEstPrincipale(res.getBoolean("estPrincipale"));
				return photo;
			}
		}		
		return null;
	}
	
	
	
	public Photo trouverPhotoPrincipaleHotel(int idHotel) throws PhotoException, SQLException{
		
		String sql = "SELECT * FROM photos 	WHERE id_hotel = ? AND est_principale = 'true'";
		
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				){
			ps.setInt(1, idHotel);
			ResultSet res = ps.executeQuery();
			while(res.next()) {
				Photo photo = new Photo();
				photo.setId(res.getInt("id"));
				photo.setChemin(res.getString("chemin"));
				photo.setIdHotel(res.getInt("id_hotel"));
				photo.setEstPrincipale(res.getBoolean("est_principale"));
				return photo;
			}
		}		
		return null;
	}
	
	public Photo trouverPhotoPrincipaleChambre(int idChambre) throws PhotoException, SQLException{
		
		String sql = "SELECT * FROM photos 	WHERE id_chambre = ? AND estPrincipale = 'true'";
		
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				){
			ps.setInt(1, idChambre);
			ResultSet res = ps.executeQuery();
			while(res.next()) {
				Photo photo = new Photo();
				photo.setId(res.getInt("id"));
				photo.setChemin(res.getString("chemin"));
				photo.setIdChambre(res.getInt("id_chambre"));
				photo.setEstPrincipale(res.getBoolean("est_principale"));
				return photo;
			}
		}		
		return null;
	}
	
	public void ajouter(Photo photo) throws SQLException{
		boolean chambre = photo.getIdChambre()== null || photo.getIdChambre()==0 ;
		String sql = "INSERT INTO photos(" + (chambre?"id_hotel":"id_chambre" )+ ", chemin, est_principale) VALUES ( ?, ? , ?)";
		int idChambreHotel = (chambre?photo.getIdHotel():photo.getIdChambre());
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				){
			ps.setInt(1, idChambreHotel);
			ps.setString(2, photo.getChemin());
			ps.setBoolean(3, photo.isEstPrincipale());
			ps.executeUpdate();
		}
	}
	
	
	public void supprimer(Photo photo) throws SQLException{
		
		String sql = "INSERT INTO photos(" + (photo.getIdChambre()==0?"id_hotel":"id_chambre" )+ ", chemin, est_principale) VALUES ( ?, ? , ?)";
		int idChambreHotel = (photo.getIdChambre()==0?photo.getIdHotel():photo.getIdHotel());
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				){
			ps.setInt(1, idChambreHotel);
			ps.setString(2, photo.getChemin());
			ps.setBoolean(3, photo.isEstPrincipale());
			ps.executeUpdate();
		}
	}


	public void definirPrincipale(Photo photo) throws SQLException {
		
		String sql = "UPDATE photos SET estPrincipale = 'true' WHERE id = ?";
		try(Connection conn = ConnexionBd.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				){
			ps.setInt(1, photo.getId());
			ps.executeUpdate();
		}
		
	}
	
}
