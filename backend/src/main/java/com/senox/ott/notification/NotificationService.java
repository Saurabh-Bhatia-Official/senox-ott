package com.senox.ott.notification;

import com.senox.ott.config.AppProperties;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final AppProperties properties;
    private final JavaMailSender mailSender;

    public NotificationService(NotificationRepository notificationRepository,
                               AppProperties properties,
                               @Autowired(required = false) JavaMailSender mailSender) {
        this.notificationRepository = notificationRepository;
        this.properties = properties;
        this.mailSender = mailSender;
    }

    public Notification sendInApp(Long userId, String title, String body) {
        Notification n = new Notification();
        n.setUserId(userId);
        n.setChannel("IN_APP");
        n.setTitle(title);
        n.setBody(body);
        n.setDeliveryStatus("SENT");
        return notificationRepository.save(n);
    }

    public Notification sendEmail(Long userId, String toEmail, String subject, String body) {
        Notification n = new Notification();
        n.setUserId(userId);
        n.setChannel("EMAIL");
        n.setTitle(subject);
        n.setBody(body);
        if (mailSender != null && toEmail != null && !toEmail.isBlank()) {
            try {
                SimpleMailMessage msg = new SimpleMailMessage();
                msg.setTo(toEmail);
                msg.setSubject(subject);
                msg.setText(body);
                mailSender.send(msg);
                n.setDeliveryStatus("SENT");
            } catch (Exception ex) {
                n.setDeliveryStatus("QUEUED");
            }
        } else {
            n.setDeliveryStatus("QUEUED");
        }
        return notificationRepository.save(n);
    }

    public Notification sendDltSms(Long userId, String mobile, String templateId, String body) {
        Notification n = new Notification();
        n.setUserId(userId);
        n.setChannel("SMS");
        n.setTitle("SMS Alert");
        n.setBody(body);
        n.setDltTemplateId(templateId);
        boolean configured = properties.getSms().getApiKey() != null && !properties.getSms().getApiKey().isBlank();
        n.setDeliveryStatus(configured ? "SENT" : "QUEUED");
        return notificationRepository.save(n);
    }

    public Notification sendPush(Long userId, String title, String body) {
        Notification n = new Notification();
        n.setUserId(userId);
        n.setChannel("PUSH");
        n.setTitle(title);
        n.setBody(body);
        n.setDeliveryStatus("SENT");
        return notificationRepository.save(n);
    }
}
