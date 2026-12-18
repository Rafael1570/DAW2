package org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.services;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.Locale;
import java.util.Map;

@Service
public class AppUrlServiceImpl implements AppUrlService {

    private final URI publicBaseUrl;
    private final String resetPath;

    public AppUrlServiceImpl(@Value("${app.public-base-url}") URI publicBaseUrl,
                             @Value("${app.password-reset.path}") String resetPath) {
        if (publicBaseUrl.getHost() == null || publicBaseUrl.getUserInfo() != null
                || publicBaseUrl.getQuery() != null || publicBaseUrl.getFragment() != null
                || (!"http".equalsIgnoreCase(publicBaseUrl.getScheme())
                && !"https".equalsIgnoreCase(publicBaseUrl.getScheme()))) {
            throw new IllegalArgumentException("app.public-base-url debe ser una URL HTTP(S) absoluta");
        }
        this.publicBaseUrl = publicBaseUrl;
        this.resetPath = resetPath;
    }

    @Override
    public String buildResetUrl(String rawToken, Locale locale) {
        return buildUrl(resetPath, Map.of("token", rawToken, "lang", locale.getLanguage()));
    }

    @Override
    public String buildUrl(String path, Map<String, String> queryParams) {
        UriComponentsBuilder builder = UriComponentsBuilder.fromUri(publicBaseUrl).path(path);
        queryParams.keySet().forEach(name -> builder.queryParam(name, "{" + name + "}"));
        return builder.encode().buildAndExpand(queryParams).toUriString();
    }
}
