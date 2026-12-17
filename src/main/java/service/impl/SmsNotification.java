package service.impl;
import service.NotificationService;

public class SmsNotification implements NotificationService {
    @Override
    public void sendNotification(String message, String recipient) {
        if (recipient.matches("^\\d{11}$")) {
            System.out.printf("[SMS] На номер [%s] отправлено письмо: %s%n", recipient, message);
        } else {
            System.out.println("[Система] Неверный номер телефона");
        }
    }
}
