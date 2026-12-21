package ma.est.hotelservices.service;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;
import ma.est.hotelservices.modele.StatutReservation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ReservationServiceTest {
    private ReservationService service;
    private NotificationService notificationService;
    private Chambre chambre;

    @BeforeEach
    void preparer() {
        DisponibiliteService disponibiliteService = new DisponibiliteService();
        notificationService = new NotificationService();
        service = new ReservationService(disponibiliteService, notificationService);
        chambre = new Chambre("CH101", 2);
    }

    // ---------- reserver() ----------
    @Test
    void reservationDisponibleDoitEtreConfirmeeEtNotifieeLocalement() {
        Reservation reservation = service.reserver(chambre, demande(5, 10, 2), "C01");

        assertNotNull(reservation);
        assertAll(
                () -> assertEquals("R01", reservation.getId()),
                () -> assertEquals("C01", reservation.getIdClient()),
                () -> assertEquals("CH101", reservation.getNumeroChambre()),
                () -> assertEquals(StatutReservation.CONFIRMEE, reservation.getStatut())
        );
        assertEquals(1, service.getReservations().size());
        assertEquals(1, notificationService.getNotifications().size());
        assertEquals("C01", notificationService.getNotifications().get(0)
                .getDestinataire());
    }

    @Test
    void reservationEnConflitNeDoitPasEtreAjoutee() {
        service.reserver(chambre, demande(5, 10, 2), "C01");

        Reservation resultat = service.reserver(chambre, demande(8, 12, 2), "C02");

        assertNull(resultat);
        assertEquals(1, service.getReservations().size());
        assertEquals(1, notificationService.getNotifications().size());
    }

    @Test
    void identifiantClientVideDoitEtreRefuse() {
        assertThrows(IllegalArgumentException.class,
                () -> service.reserver(chambre, demande(5, 10, 2), " "));
        assertEquals(0, service.getReservations().size());
    }

    @Test
    void identifiantClientNulDoitEtreRefuse() {
        assertThrows(IllegalArgumentException.class,
                () -> service.reserver(chambre, demande(5, 10, 2), null));
        assertEquals(0, service.getReservations().size());
    }

    // ---------- consulter() ----------
    @Test
    void proprietaireDoitPouvoirConsulterSaReservation() {
        Reservation reservation = service.reserver(chambre, demande(5, 10, 2), "C01");

        Reservation resultat = service.consulter(reservation.getId(), "C01", false);

        assertSame(reservation, resultat);
    }

    @Test
    void autreClientNeDoitPasConsulterLaReservation() {
        Reservation reservation = service.reserver(chambre, demande(5, 10, 2), "C01");

        Reservation resultat = service.consulter(reservation.getId(), "C02", false);

        assertNull(resultat);
    }

    @Test
    void receptionDoitPouvoirConsulterLaReservation() {
        Reservation reservation = service.reserver(chambre, demande(5, 10, 2), "C01");

        Reservation resultat = service.consulter(reservation.getId(), "REC01", true);

        assertSame(reservation, resultat);
    }

    @Test
    void consulterIdentifiantInexistantSurListeVideDoitRetournerNull() {
        assertNull(service.consulter("R99", "C01", false));
    }

    @Test
    void consulterIdentifiantInexistantSurListeNonVideDoitRetournerNull() {
        service.reserver(chambre, demande(5, 10, 2), "C01");

        assertNull(service.consulter("R99", "C01", false));
    }

    // ---------- annuler() ----------
    @Test
    void proprietaireDoitPouvoirAnnulerSaReservation() {
        Reservation reservation = service.reserver(chambre, demande(5, 10, 2), "C01");

        boolean resultat = service.annuler(reservation.getId(), "C01", false);

        assertAll(
                () -> assertTrue(resultat),
                () -> assertEquals(StatutReservation.ANNULEE, reservation.getStatut()),
                () -> assertEquals(2, notificationService.getNotifications().size())
        );
    }

    @Test
    void receptionDoitPouvoirAnnulerLaReservationDunClient() {
        Reservation reservation = service.reserver(chambre, demande(5, 10, 2), "C01");

        boolean resultat = service.annuler(reservation.getId(), "REC01", true);

        assertTrue(resultat);
        assertEquals(StatutReservation.ANNULEE, reservation.getStatut());
    }

    @Test
    void clientNeDoitPasAnnulerLaReservationDunAutreClient() {
        Reservation reservation = service.reserver(chambre, demande(5, 10, 2), "C01");

        boolean resultat = service.annuler(reservation.getId(), "C02", false);

        assertFalse(resultat);
        assertEquals(StatutReservation.CONFIRMEE, reservation.getStatut());
        assertEquals(1, notificationService.getNotifications().size());
    }

    @Test
    void doubleAnnulationDoitRetournerFalseSansNotificationSupplementaire() {
        Reservation reservation = service.reserver(chambre, demande(5, 10, 2), "C01");
        service.annuler(reservation.getId(), "C01", false);

        boolean resultat = service.annuler(reservation.getId(), "C01", false);

        assertFalse(resultat);
        assertEquals(2, notificationService.getNotifications().size());
    }

    @Test
    void annulerReservationInexistanteDoitRetournerFalse() {
        assertFalse(service.annuler("R99", "C01", false));
    }

    // ---------- helper ----------
    private Demande demande(int jourArrivee, int jourDepart, int personnes) {
        return new Demande(LocalDate.of(2027, 6, jourArrivee),
                LocalDate.of(2027, 6, jourDepart), personnes);
    }
}