package ma.est.hotelservices.modele;

import static org.junit.jupiter.api.Assertions.assertFalse;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class DemandeTest {

    // Cas 1 : arrivee == null
    @Test
    void arriveeNulleDoitRendreLesDatesInvalides() {
        Demande demande = new Demande(null, LocalDate.of(2027, 6, 10), 2);

        assertFalse(demande.datesValides());
    }

    // Cas 2 : depart == null
    @Test
    void departNulDoitRendreLesDatesInvalides() {
        Demande demande = new Demande(LocalDate.of(2027, 6, 8), null, 2);

        assertFalse(demande.datesValides());
    }

    // Cas 3 : arrivee == depart (0 nuit)
    @Test
    void arriveeEgaleDepartDoitRendreLesDatesInvalides() {
        Demande demande = demande(10, 10, 2);

        assertFalse(demande.datesValides());
    }

    // Cas 4 : arrivee apres depart (dates inversees)
    @Test
    void arriveeApresDepartDoitRendreLesDatesInvalides() {
        Demande demande = demande(12, 10, 2);

        assertFalse(demande.datesValides());
    }

    private Demande demande(int jourArrivee, int jourDepart, int personnes) {
        return new Demande(LocalDate.of(2027, 6, jourArrivee),
                LocalDate.of(2027, 6, jourDepart), personnes);
    }
}