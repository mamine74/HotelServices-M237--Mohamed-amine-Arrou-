package ma.est.hotelservices.service;

import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;
import ma.est.hotelservices.modele.StatutReservation;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class ReservationIntegrationTest {

    @Test
    void conflitEntreDeuxClients_bloqueLaSecondeReservation() {
        DisponibiliteService dispo = new DisponibiliteService();
        NotificationService notif = new NotificationService();
        ReservationService reservationService = new ReservationService(dispo, notif);

        Chambre ch101 = new Chambre("CH101", 2);
        Demande demandeC01 = new Demande(LocalDate.of(2027, 7, 10), LocalDate.of(2027, 7, 15), 2);
        Demande demandeC02 = new Demande(LocalDate.of(2027, 7, 12), LocalDate.of(2027, 7, 14), 2);

        Reservation r1 = reservationService.reserver(ch101, demandeC01, "C01");
        Reservation r2 = reservationService.reserver(ch101, demandeC02, "C02");

        assertNotNull(r1);
        assertNull(r2);
        assertEquals(1, reservationService.getReservations().size());
        assertEquals(1, notif.getNotifications().size());
    }

    @Test
    void annulationLibereLaChambre_pourUnAutreClient() {
        DisponibiliteService dispo = new DisponibiliteService();
        NotificationService notif = new NotificationService();
        ReservationService reservationService = new ReservationService(dispo, notif);

        Chambre ch101 = new Chambre("CH101", 2);
        Demande demandeC01 = new Demande(LocalDate.of(2027, 7, 10), LocalDate.of(2027, 7, 15), 2);
        Demande demandeC02 = new Demande(LocalDate.of(2027, 7, 12), LocalDate.of(2027, 7, 14), 2);

        Reservation r1 = reservationService.reserver(ch101, demandeC01, "C01");
        assertNotNull(r1);
        assertNull(reservationService.reserver(ch101, demandeC02, "C02"));
        assertTrue(reservationService.annuler(r1.getId(), "C01", false));

        Reservation r2 = reservationService.reserver(ch101, demandeC02, "C02");

        assertNotNull(r2);
        assertTrue(reservationService.getReservations().contains(r2));
        long actives = reservationService.getReservations().stream()
                .filter(r -> r.getStatut() == StatutReservation.CONFIRMEE)
                .count();
        assertEquals(1, actives);
        assertEquals(3, notif.getNotifications().size());
    }

    @Test
    void consultationClient_filtreUniquementSesReservations() {
        DisponibiliteService dispo = new DisponibiliteService();
        NotificationService notif = new NotificationService();
        ReservationService reservationService = new ReservationService(dispo, notif);

        Chambre ch101 = new Chambre("CH101", 2);
        Chambre ch102 = new Chambre("CH102", 2);

        Reservation r1 = reservationService.reserver(
                ch101, new Demande(LocalDate.of(2027, 7, 1), LocalDate.of(2027, 7, 5), 2), "C01");
        Reservation r2 = reservationService.reserver(
                ch101, new Demande(LocalDate.of(2027, 7, 10), LocalDate.of(2027, 7, 15), 2), "C01");
        Reservation r3 = reservationService.reserver(
                ch102, new Demande(LocalDate.of(2027, 7, 10), LocalDate.of(2027, 7, 15), 2), "C02");

        assertAll(
                () -> assertSame(r1, reservationService.consulter(r1.getId(), "C01", false)),
                () -> assertSame(r2, reservationService.consulter(r2.getId(), "C01", false)),
                () -> assertNull(reservationService.consulter(r3.getId(), "C01", false)),
                () -> assertSame(r3, reservationService.consulter(r3.getId(), "C02", false)),
                () -> assertNull(reservationService.consulter(r1.getId(), "C02", false)),
                () -> assertNull(reservationService.consulter(r2.getId(), "C02", false)),
                () -> assertEquals(3, reservationService.getReservations().size()),
                () -> assertSame(r1, reservationService.consulter(r1.getId(), "REC01", true)),
                () -> assertSame(r3, reservationService.consulter(r3.getId(), "REC01", true))
        );
    }
}