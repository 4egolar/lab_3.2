package service.impl;
import service.NotificationService;

public class EmailNotification implements NotificationService {
    @Override
    public void sendNotification(String message, String recipient) {
        if (recipient.matches("[A-Za-zА-Яа-я0-9+_.-]+@(.+)$")) {
            System.out.printf("[EMAIL] На адрес <%s> отправлено письмо: %s%n", recipient, message);
        } else {
            System.out.println("[Система] Неверный адрес электронной почты");
        }
    }
}
