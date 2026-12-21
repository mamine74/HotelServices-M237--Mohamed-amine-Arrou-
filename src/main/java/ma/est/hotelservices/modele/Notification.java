package ma.est.hotelservices.modele;

/** Une notification simulée, sans envoi vers un service externe. */
public class Notification {
    private final String destinataire;
    private final String message;

    public Notification(String destinataire, String message) {
        this.destinataire = destinataire;
        this.message = message;
    }

    public String getDestinataire() {
        return destinataire;
    }

    public String getMessage() {
        return message;
    }
}
