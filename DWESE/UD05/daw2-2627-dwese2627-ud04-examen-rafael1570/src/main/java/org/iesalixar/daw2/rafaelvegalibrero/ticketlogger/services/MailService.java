package org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.services;

import java.util.Locale;
import java.util.Map;

public interface MailService {

    boolean isConfigured();

    void sendText(String to, String subject, String text);

    void sendHtml(String to, String subject, String html);

    void sendTemplate(String to, String subjectKey, String templateName,
                      Map<String, Object> variables, Locale locale);
}
