package ma.est.hotelservices;



import ma.est.hotelservices.modele.Chambre;

import ma.est.hotelservices.modele.Demande;

import ma.est.hotelservices.service.DisponibiliteService;

import ma.est.hotelservices.service.NotificationService;

import ma.est.hotelservices.service.RechercheService;

import ma.est.hotelservices.service.ReservationService;



import java.time.LocalDate;

import java.util.ArrayList;

import java.util.List;



public class ProfilageMain {



    public static void main(String[] args) throws InterruptedException {

        DisponibiliteService dispo = new DisponibiliteService();

        NotificationService notif = new NotificationService();

        RechercheService recherche = new RechercheService();

        ReservationService reservationService = new ReservationService(dispo, notif);



// 1. Génération d'un catalogue de 2 000 chambres

        List<Chambre> catalogue = new ArrayList<>();

        for (int i = 1; i <= 2000; i++) {

            catalogue.add(new Chambre("CH" + i, (i % 4) + 1));

        }



// 2. Enregistrement de 1 000 réservations actives

        Demande periodeOccupee = new Demande(LocalDate.of(2027, 7, 1), LocalDate.of(2027, 7, 10), 2);

        for (int i = 0; i < 1000; i++) {

            reservationService.reserver(catalogue.get(i), periodeOccupee, "CLIENT_" + i);

        }



        System.out.println("Démarrage de la boucle de charge pour profilage...");

        Demande requete = new Demande(LocalDate.of(2027, 7, 5), LocalDate.of(2027, 7, 8), 2);



// 3. Boucle de 5 000 recherches successives (durée ~15-30 secondes pour VisualVM/JFR)

        for (int tour = 0; tour < 5000; tour++) {

            recherche.rechercher(catalogue, requete, reservationService.getReservations(), dispo);

            if (tour % 100 == 0) {

                System.out.println("Itération : " + tour);

                Thread.sleep(500); // Laisse le temps d'observer le graphique mémoire

            }

        }

        System.out.println("Profilage terminé.");

    }

}