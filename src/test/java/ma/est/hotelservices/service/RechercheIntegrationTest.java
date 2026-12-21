package ma.est.hotelservices.service;

import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RechercheIntegrationTest {

    @Test
    void rechercheExclutChambreReservee_etFiltreParCapacite() {
        DisponibiliteService dispo = new DisponibiliteService();
        NotificationService notif = new NotificationService();
        RechercheService rechercheService = new RechercheService();
        ReservationService reservationService = new ReservationService(dispo, notif);

        Chambre ch101 = new Chambre("CH101", 2);
        Chambre ch102 = new Chambre("CH102", 4);
        Chambre ch103 = new Chambre("CH103", 2);
        List<Chambre> catalogue = List.of(ch101, ch102, ch103);

        reservationService.reserver(
                ch101, new Demande(LocalDate.of(2027, 8, 1), LocalDate.of(2027, 8, 5), 2), "C01");

        Demande recherche2Pers = new Demande(LocalDate.of(2027, 8, 2), LocalDate.of(2027, 8, 4), 2);
        List<Chambre> dispo2Pers = rechercheService.rechercher(
                catalogue, recherche2Pers, reservationService.getReservations(), dispo);

        Demande recherche3Pers = new Demande(LocalDate.of(2027, 8, 2), LocalDate.of(2027, 8, 4), 3);
        List<Chambre> dispo3Pers = rechercheService.rechercher(
                catalogue, recherche3Pers, reservationService.getReservations(), dispo);

        assertEquals(2, dispo2Pers.size());
        assertEquals(List.of("CH102", "CH103"),
                dispo2Pers.stream().map(Chambre::getNumero).toList());

        assertEquals(1, dispo3Pers.size());
        assertEquals("CH102", dispo3Pers.get(0).getNumero());
    }

    @Test
    void annulationReintegreLaChambreDansLaRecherche() {
        DisponibiliteService dispo = new DisponibiliteService();
        NotificationService notif = new NotificationService();
        RechercheService rechercheService = new RechercheService();
        ReservationService reservationService = new ReservationService(dispo, notif);

        Chambre ch101 = new Chambre("CH101", 2);
        Chambre ch102 = new Chambre("CH102", 4);
        Chambre ch103 = new Chambre("CH103", 2);
        List<Chambre> catalogue = List.of(ch101, ch102, ch103);

        Reservation r1 = reservationService.reserver(
                ch101, new Demande(LocalDate.of(2027, 8, 1), LocalDate.of(2027, 8, 5), 2), "C01");
        assertNotNull(r1);

        assertTrue(reservationService.annuler(r1.getId(), "C01", false));

        Demande recherche2Pers = new Demande(LocalDate.of(2027, 8, 2), LocalDate.of(2027, 8, 4), 2);
        List<Chambre> dispoApresAnnulation = rechercheService.rechercher(
                catalogue, recherche2Pers, reservationService.getReservations(), dispo);

        assertEquals(3, dispoApresAnnulation.size());
        assertEquals(List.of("CH101", "CH102", "CH103"),
                dispoApresAnnulation.stream().map(Chambre::getNumero).toList());
    }
}