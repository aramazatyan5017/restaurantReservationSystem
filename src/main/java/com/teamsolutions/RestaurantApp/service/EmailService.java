package com.teamsolutions.RestaurantApp.service;

import com.teamsolutions.RestaurantApp.entity.enums.Language;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * @author aram.azatyan | 3/9/2026 5:22 PM
 */
@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    @Autowired
    private JavaMailSender mailSender;

    @Value("${app.mail.from}")
    private String fromEmail;

    @Value("${app.base-url}")
    private String baseUrl;

    @Async
    public void sendBookingConfirmation(String to, String restaurantName, LocalDate date,
                                        LocalTime time, int partySize, Language language) {
        String subject = getBookingConfirmationSubject(language);
        String body = String.format(getBookingConfirmationBody(language),
                restaurantName, date, time, partySize);
        sendEmail(to, subject, body);
    }

    @Async
    public void sendCancellationConfirmation(String to, String restaurantName, LocalDate date,
                                             LocalTime time, Language language) {
        String subject = getCancellationSubject(language);
        String body = String.format(getCancellationBody(language), restaurantName, date, time);
        sendEmail(to, subject, body);
    }

    @Async
    public void sendBookingReminder(String to, String restaurantName, LocalDate date,
                                    LocalTime time, Language language) {
        String subject = getReminderSubject(language);
        String body = String.format(getReminderBody(language), restaurantName, date, time);
        sendEmail(to, subject, body);
    }

    @Async
    public void sendPasswordResetEmail(String to, String token, Language language) {
        String subject = "Password Reset";
        String resetLink = baseUrl + "/reset-password?token=" + token;
        String body = "Click the following link to reset your password: " + resetLink;
        sendEmail(to, subject, body);
    }

    @Async
    public void sendRestaurantApprovalNotification(String to, String restaurantName,
                                                   boolean approved, Language language) {
        String subject = approved ? "Restaurant Approved" : "Restaurant Rejected";
        String body = String.format("Your restaurant '%s' has been %s.",
                restaurantName, approved ? "approved" : "rejected");
        sendEmail(to, subject, body);
    }

    private void sendEmail(String to, String subject, String body) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(fromEmail);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(body, true);
            mailSender.send(message);
        } catch (MessagingException e) {
            log.error("Failed to send email to {}: {}", to, e.getMessage());
        }
    }

    private String getBookingConfirmationSubject(Language lang) {
        switch (lang) {
            case AM: return "Ամրագրման հաստատում";
            case RU: return "Подтверждение бронирования";
            default: return "Booking Confirmation";
        }
    }

    private String getBookingConfirmationBody(Language lang) {
        switch (lang) {
            case AM: return "Ձեր delays delays delays ամրdelays delays ագdelays delays delays delays delays delays delays delays delays delays delays delays delays delays delays delays resses. Delays Restaurant: %s, Ամdelays delays delays delays delays delays delays delays resses: %s, Resses: %s, Resses: %d";
            case RU: return "Ваше бронирование подтверждено. Ресторан: %s, Дата: %s, Время: %s, Кол-во гостей: %d";
            default: return "Your booking is confirmed. Restaurant: %s, Date: %s, Time: %s, Party size: %d";
        }
    }

    private String getCancellationSubject(Language lang) {
        switch (lang) {
            case AM: return " Delays resses";
            case RU: return "Отмена бронирования";
            default: return "Reservation Cancelled";
        }
    }

    private String getCancellationBody(Language lang) {
        switch (lang) {
            case AM: return "Resses: %s, Resses: %s, Resses: %s";
            case RU: return "Ваше бронирование в ресторане %s на %s в %s отменено.";
            default: return "Your reservation at %s on %s at %s has been cancelled.";
        }
    }

    private String getReminderSubject(Language lang) {
        switch (lang) {
            case AM: return "Resses reminder";
            case RU: return "Напоминание о бронировании";
            default: return "Reservation Reminder";
        }
    }

    private String getReminderBody(Language lang) {
        switch (lang) {
            case AM: return "Resses: %s, Resses: %s, Resses: %s";
            case RU: return "Напоминаем о вашем бронировании: %s, %s, %s";
            default: return "Reminder: You have a reservation at %s on %s at %s";
        }
    }
}
