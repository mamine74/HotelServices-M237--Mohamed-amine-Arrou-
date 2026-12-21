package ma.est.hotelservices.service;

import java.util.List;
import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;

/** Vérifie si une chambre peut accepter une demande. */
public class DisponibiliteService {

    public boolean disponible(Chambre chambre, Demande demande,
                              List<Reservation> reservations) {
        if (chambre == null) {
            return false;
        }
        if (demande == null) {
            return false;
        }
        if (!demande.datesValides()) {
            return false;
        }
        if (demande.getNombrePersonnes() <= 0
                || demande.getNombrePersonnes() > chambre.getCapacite()) {
            return false;
        }
        if (reservations != null) {
            for (Reservation reservation : reservations) {
                if (reservation.estEnConflit(chambre, demande)) {
                    return false;
                }
            }
        }
        return true;
    }
}
