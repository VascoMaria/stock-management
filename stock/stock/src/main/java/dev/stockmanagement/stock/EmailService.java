package dev.stockmanagement.stock;

import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import javax.mail.MessagingException;
import java.io.File;
import java.util.List;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    public void sendProductDetailsEmail(String to, String subject, String body, List<File> attachments) throws MessagingException, jakarta.mail.MessagingException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true);

        helper.setTo(to);
        helper.setSubject(subject);
        helper.setText(body);

        // Adicionar os anexos
        if (attachments != null && !attachments.isEmpty()) {
            for (File file : attachments) {
                helper.addAttachment(file.getName(), file);
            }
        }

        mailSender.send(message);
    }
}
