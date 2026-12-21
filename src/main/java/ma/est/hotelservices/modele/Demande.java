package ma.est.hotelservices.modele;

import java.time.LocalDate;

/** Les informations d'une demande de séjour. */
public class Demande {
    private final LocalDate arrivee;
    private final LocalDate depart;
    private final int nombrePersonnes;

    public Demande(LocalDate arrivee, LocalDate depart, int nombrePersonnes) {
        this.arrivee = arrivee;
        this.depart = depart;
        this.nombrePersonnes = nombrePersonnes;
    }

    public LocalDate getArrivee() {
        return arrivee;
    }

    public LocalDate getDepart() {
        return depart;
    }

    public int getNombrePersonnes() {
        return nombrePersonnes;
    }

    /** Une arrivée doit être strictement antérieure au départ. */
    public boolean datesValides() {
        return arrivee != null && depart != null && arrivee.isBefore(depart);
    }
}
