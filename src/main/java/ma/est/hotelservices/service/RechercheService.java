package ma.est.hotelservices.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;

/** Recherche les chambres qui satisfont une demande. */
public class RechercheService {

    public List<Chambre> rechercher(List<Chambre> chambres, Demande demande,
                                    List<Reservation> reservations,
                                    DisponibiliteService disponibiliteService) {
        List<Chambre> resultat = new ArrayList<>();
        if (chambres == null || disponibiliteService == null) {
            return resultat;
        }

        // Ce commentaire pédagogique volontairement long permet d'observer une règle de longueur de ligne dans le rapport Checkstyle sans modifier le comportement du service.
        for (Chambre chambre : chambres) {
            if (disponibiliteService.disponible(chambre, demande, reservations))
                resultat.add(chambre);
        }
        return resultat;
    }

    public int convertirCapacite(String texte) {
        try {
            return Integer.parseInt(texte);
        } catch (NumberFormatException e) {
            e.printStackTrace();
            return 0;
        }
    }
}
