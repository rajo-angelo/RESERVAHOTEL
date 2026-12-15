package model;


import exception.ReservationException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;

public class Reservation {
    private int id;
    private Client client;
    private Chambre chambre;
    private LocalDateTime date_reservation; 
    private LocalDateTime date_depart;      
    private int durree;                     
    private LocalDateTime date_expiration;  
    private String statut;
    private double prix_total;
    private int personnes;

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public Reservation() {

    }
    
    public Reservation(boolean pardefaut) {
    	if(pardefaut) {
            this.date_reservation = LocalDateTime.now();
            this.statut = "en_attente";
            this.personnes = 1;
    	}
    }
    
    public Reservation(Client client) throws ReservationException {
    	this.setClient(client);
    }
    
    public Reservation(Chambre chambre) throws ReservationException {
    	this.setChambre(chambre);
    }
    
    public Reservation(String statut) throws ReservationException {
    	this.setStatut(statut);
    }

    public Reservation(int id,String date_reservation, String date_depart, String date_expiration, String statut, double prix_total, int personnes) throws ReservationException {
        this.setId(id); 
        this.setDateReservation(date_reservation);
        this.setDateDepart(date_depart);
        this.setDateExpiration(date_expiration);
        this.setStatut(statut);
        this.setPrixTotal(prix_total);
        this.setPersonnes(personnes);
    }


    public int getId() {
        return id;
    }

    public void setId(int id) throws ReservationException {
        if (id < 0) {
            throw new ReservationException("L'ID de réservation doit être un entier positif !");
        }
        this.id = id;
    }

    public Client getClient() {
        return client;
    }

    public void setClient(Client client) throws ReservationException {
        if (client == null) {
            throw new ReservationException("Aucun client trouvé pour la réservation !");
        }
        this.client = client;
    }

    public Chambre getChambre() {
        return chambre;
    }

    public void setChambre(Chambre chambre) throws ReservationException {
        if (chambre == null) {
            throw new ReservationException("Aucune chambre trouvée pour la réservation !");
        }
        this.chambre = chambre;
        this.calculerDurreeExpirationEtPrix();
    }


    public String getDateReservation() {
        return (date_reservation != null) ? date_reservation.format(FORMATTER) : null;
    }

    public void setDateReservation(String date_reservation) throws ReservationException {
        if (date_reservation == null || date_reservation.trim().isEmpty()) {
            throw new ReservationException("La date de réservation ne peut pas être vide !");
        }
        try {
            this.date_reservation = LocalDateTime.parse(date_reservation, FORMATTER);
        } catch (DateTimeParseException e) {
            throw new ReservationException("Format invalide ! Utilisez JJ/MM/AAAA HH:mm (ex: 15/08/2026 14:00).");
        }
    }

    public String getDateDepart() {
        return (date_depart != null) ? date_depart.format(FORMATTER) : null;
    }

    public void setDateDepart(String date_depart) throws ReservationException {
        if (date_depart == null || date_depart.trim().isEmpty()) {
            throw new ReservationException("La date et l'heure réservées (départ) ne peuvent pas être vides !");
        }
        try {
        	date_depart =date_depart.replace("T"," ");
            LocalDateTime debut = LocalDateTime.parse(date_depart, FORMATTER);
            if (this.date_reservation != null && debut.isBefore(this.date_reservation)) {
                throw new ReservationException("La date réservée ne peut pas être antérieure au moment de la commande !");
            }
            this.date_depart = debut;
            
            this.calculerDurreeExpirationEtPrix();
        } catch (DateTimeParseException e) {
            throw new ReservationException("Format invalide ! Utilisez JJ/MM/AAAA HH:mm (ex: 15/08/2026 16:00).");
        }
    }



    public int getDurree() {
        return durree;
    }

    public void setDurree(int durree) throws ReservationException {
        if (durree <= 0) {
            throw new ReservationException("La durée de réservation doit être d'au moins 1 heure !");
        }
        this.durree = durree;
        this.calculerDurreeExpirationEtPrix();
    }


    public String getDateExpiration() {
        return (date_expiration != null) ? date_expiration.format(FORMATTER) : null;
    }
    
    public void setDateExpiration(String date_expiration) throws ReservationException {
        if (date_expiration == null || date_expiration.trim().isEmpty()) {
            throw new ReservationException("La date  et l'heure expiration ne peuvent pas être vides !");
        }
        try {
        	date_expiration = date_expiration.replace("T", " ");
            LocalDateTime fin = LocalDateTime.parse(date_expiration, FORMATTER);
            if (this.date_depart != null && date_depart.isAfter(fin)) {
                throw new ReservationException("La date d'expiration ne peut pas être antérieure a la  de depart !");
            }
            this.date_expiration = fin;
            this.calculerDurreeExpirationEtPrix();
        } catch (DateTimeParseException e) {
            throw new ReservationException("Format invalide ! Utilisez JJ/MM/AAAA HH:mm (ex: 15/08/2026 16:00).");
        }
    }



    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) throws ReservationException {
        if (statut == null || statut.trim().isEmpty()) {
            throw new ReservationException("Le statut de la réservation est obligatoire !");
        }
        this.statut = statut;
    }

    public double getPrixTotal() {
        return prix_total;
    }

    public void setPrixTotal(double prix_total) throws ReservationException {
        if (prix_total < 0) {
            throw new ReservationException("Le prix total ne peut pas être négatif !");
        }
        this.prix_total = prix_total;
    }
    
    public void setPersonnes(int personnes) throws ReservationException {
        if (personnes < 1 || personnes > 1000) {
            throw new ReservationException("L'effectif  de personnes doit être entre 1 et 1000 personnes !");
        }
        this.personnes = personnes;
    }
    
    public int getPersonnes() {
        return personnes;
    }


    private void calculerDurreeExpirationEtPrix() throws ReservationException {
        if (this.date_depart != null && this.durree > 0) {
            this.date_expiration = this.date_depart.plusHours(this.durree);
        }
        else if(this.date_expiration != null && this.date_depart != null) {
            long minutes = ChronoUnit.MINUTES.between(this.date_depart, this.date_expiration);
            long heures = (long) Math.ceil(minutes / 60.0);

            this.setDurree((int) heures);
            
        }

        System.out.println("Date depart "+ this.getDateDepart() + "Date Expiration : "+ this.getDateExpiration() + " Durree :" + this.getDurree() +"h");
        if (chambre != null && durree > 0) {
            this.setPrixTotal(durree * chambre.getPrix());
        }
    }
}
