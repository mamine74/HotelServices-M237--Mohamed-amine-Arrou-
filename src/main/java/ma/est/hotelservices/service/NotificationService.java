package ma.est.hotelservices.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import ma.est.hotelservices.modele.Notification;

/** Conserve les notifications en mémoire, sans aucun envoi réel. */
public class NotificationService {
    private final List<Notification> notifications = new ArrayList<>();

    public void simuler(String destinataire, String message) {
        notifications.add(new Notification(destinataire, message));
        System.out.println("Notification pour " + destinataire + " : " + message);
    }

    public List<Notification> getNotifications() {
        return Collections.unmodifiableList(notifications);
    }
}
