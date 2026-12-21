package ma.est.hotelservices.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;
import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class DisponibiliteServiceTest {
    private DisponibiliteService service;
    private Chambre chambre;

    @BeforeEach
    void preparer() {
        service = new DisponibiliteService();
        chambre = new Chambre("CH101", 2);
    }

    // ---------- cas deja presents ----------
    @Test
    void chambreNulleDoitEtreRefusee() {
        Demande demande = demande(8, 12, 2);

        assertFalse(service.disponible(null, demande, List.of()));
    }

    @Test
    void demandeNulleDoitEtreRefusee() {
        assertFalse(service.disponible(chambre, null, List.of()));
    }

    @Test
    void listeVideDoitRendreLaChambreDisponible() {
        Demande demande = demande(8, 12, 2);

        assertTrue(service.disponible(chambre, demande, List.of()));
    }

    // ---------- Etape 2.1 : capacite invalide ----------
    @ParameterizedTest
    @ValueSource(ints = {0, -1, 3})
    void capaciteInvalideDoitEtreRefusee(int nbPersonnes) {
        Demande demande = demande(8, 12, nbPersonnes);

        assertFalse(service.disponible(chambre, demande, List.of()));
    }

    // ---------- Etape 2.2 : dates invalides ----------
    @ParameterizedTest
    @CsvSource({
            "10, 10",
            "12, 10"
    })
    void datesInvalidesDoiventEtreRefusees(int jourArrivee, int jourDepart) {
        Demande demande = demande(jourArrivee, jourDepart, 1);

        assertFalse(service.disponible(chambre, demande, List.of()));
    }

    @Test
    void arriveeNulleDoitEtreRefusee() {
        Demande demande = new Demande(null, LocalDate.of(2027, 6, 12), 1);

        assertFalse(service.disponible(chambre, demande, List.of()));
    }

    @Test
    void departNulDoitEtreRefuse() {
        Demande demande = new Demande(LocalDate.of(2027, 6, 8), null, 1);

        assertFalse(service.disponible(chambre, demande, List.of()));
    }

    // ---------- Etape 2.2 : bornes face a la reservation du 5 au 10 ----------
    @ParameterizedTest
    @CsvSource({
            "2, 5, true",
            "10, 12, true",
            "8, 12, false",
            "4, 11, false"
    })
    void bornesDeSejourFaceAUneReservationExistante(
            int jourArrivee, int jourDepart, boolean attendu) {
        Reservation reservation = reservation(5, 10);
        Demande demande = demande(jourArrivee, jourDepart, 2);

        boolean resultat = service.disponible(chambre, demande, List.of(reservation));

        assertEquals(attendu, resultat);
    }

    // ---------- Etape 2.3 : liste de reservations nulle ----------
    @Test
    void listeDeReservationsNulleDoitRendreLaChambreDisponible() {
        Demande demande = demande(8, 12, 2);

        assertTrue(service.disponible(chambre, demande, null));
    }

    // ---------- helpers ----------
    private Demande demande(int jourArrivee, int jourDepart, int personnes) {
        return new Demande(LocalDate.of(2027, 6, jourArrivee),
                LocalDate.of(2027, 6, jourDepart), personnes);
    }

    private Reservation reservation(int jourArrivee, int jourDepart) {
        return new Reservation("R01", "C01", "CH101",
                LocalDate.of(2027, 6, jourArrivee),
                LocalDate.of(2027, 6, jourDepart));
    }
}