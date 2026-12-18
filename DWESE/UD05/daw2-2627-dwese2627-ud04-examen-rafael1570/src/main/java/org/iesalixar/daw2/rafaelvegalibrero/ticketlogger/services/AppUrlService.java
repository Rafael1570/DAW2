package org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.services;

import java.util.Locale;
import java.util.Map;

public interface AppUrlService {

    String buildResetUrl(String rawToken, Locale locale);

    String buildUrl(String path, Map<String, String> queryParams);
}
