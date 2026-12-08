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
    private String status;
    private double prix_total;

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public Reservation() {
      
        this.date_reservation = LocalDateTime.now();
        this.status = "en_attente";
    }

    public Reservation(int id, Client client, Chambre chambre, String date_depart, int durree, String status) throws ReservationException {
        this.setId(id);
        this.setClient(client);
        this.setChambre(chambre);
        this.date_reservation = LocalDateTime.now(); 
        this.setDateDepart(date_depart);
        this.setDurree(durree);
        this.setStatus(status);
    }

    // --- ID ---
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
            throw new ReservationException("La date et l'heure expiration (départ) ne peuvent pas être vides !");
        }
        try {
            LocalDateTime fin = LocalDateTime.parse(date_expiration, FORMATTER);
            if (this.date_reservation != null && date_reservation.isBefore(fin)) {
                throw new ReservationException("La date d'expiration ne peut pas être antérieure au moment de la date reservee !");
            }
            this.date_expiration = fin;
            this.calculerDurreeExpirationEtPrix();
        } catch (DateTimeParseException e) {
            throw new ReservationException("Format invalide ! Utilisez JJ/MM/AAAA HH:mm (ex: 15/08/2026 16:00).");
        }
    }



    public String getStatus() {
        return status;
    }

    public void setStatus(String status) throws ReservationException {
        if (status == null || status.trim().isEmpty()) {
            throw new ReservationException("Le statut de la réservation est obligatoire !");
        }
        this.status = status;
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


    private void calculerDurreeExpirationEtPrix() throws ReservationException {
        if (this.date_depart != null && this.durree > 0) {
            this.date_expiration = this.date_depart.plusHours(this.durree);
        }
        else if(this.date_reservation != null && this.date_depart != null) {
            long minutes = ChronoUnit.MINUTES.between(this.date_reservation, this.date_depart);
            long heures = (long) Math.ceil(minutes / 60.0);

            this.setDurree((int) heures);
        }


        if (chambre != null && durree > 0) {
            this.setPrixTotal(durree * chambre.getPrix());
        }
    }
}
