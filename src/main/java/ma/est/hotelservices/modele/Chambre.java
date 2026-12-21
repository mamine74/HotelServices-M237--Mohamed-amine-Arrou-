package ma.est.hotelservices.modele;

/** Une chambre identifiée par son numéro et sa capacité. */
public class Chambre {
    private final String numero;
    private final int capacite;

    public Chambre(String numero, int capacite) {
        this.numero = numero;
        this.capacite = capacite;
    }

    public String getNumero() {
        return numero;
    }

    public int getCapacite() {
        return capacite;
    }
}
