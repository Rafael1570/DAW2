package org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.services;

import jakarta.mail.MessagingException;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Map;

@Service
public class MailServiceImpl implements MailService {

    private final ObjectProvider<JavaMailSender> mailSenders;
    private final MessageSource messageSource;
    private final SpringTemplateEngine templateEngine;
    private final String host;
    private final String from;

    public MailServiceImpl(ObjectProvider<JavaMailSender> mailSenders, MessageSource messageSource,
                           SpringTemplateEngine templateEngine, @Value("${spring.mail.host:}") String host,
                           @Value("${spring.mail.from:}") String from) {
        this.mailSenders = mailSenders;
        this.messageSource = messageSource;
        this.templateEngine = templateEngine;
        this.host = host;
        this.from = from;
    }

    @Override
    public boolean isConfigured() {
        return StringUtils.hasText(host) && StringUtils.hasText(from);
    }

    @Override
    public void sendText(String to, String subject, String text) {
        send(to, subject, text, false);
    }

    @Override
    public void sendHtml(String to, String subject, String html) {
        send(to, subject, html, true);
    }

    @Override
    public void sendTemplate(String to, String subjectKey, String templateName,
                             Map<String, Object> variables, Locale locale) {
        String subject = messageSource.getMessage(subjectKey, null, locale);
        Context context = new Context(locale, variables);
        context.setVariable("lang", locale.getLanguage());
        context.setVariable("subject", subject);

        sendHtml(to, subject, templateEngine.process(templateName, context));
    }

    private void send(String to, String subject, String body, boolean html) {
        JavaMailSender mailSender = mailSenders.getObject();
        try {
            var message = mailSender.createMimeMessage();
            var helper = new MimeMessageHelper(message, StandardCharsets.UTF_8.name());
            helper.setFrom(from);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(body, html);
            mailSender.send(message);
        } catch (MessagingException exception) {
            throw new IllegalStateException("No se pudo preparar el correo", exception);
        }
    }
}
