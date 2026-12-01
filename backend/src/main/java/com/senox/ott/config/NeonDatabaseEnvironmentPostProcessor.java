package com.senox.ott.config;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;

import java.net.URI;
import java.util.HashMap;
import java.util.Map;

public class NeonDatabaseEnvironmentPostProcessor implements EnvironmentPostProcessor {

    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
        String rawUrl = firstNonBlank(
                environment.getProperty("NEON_DATABASE_URL"),
                environment.getProperty("DATABASE_URL")
        );
        if (rawUrl == null) {
            return;
        }
        String trimmed = rawUrl.trim();
        if (trimmed.startsWith("psql ")) {
            trimmed = trimmed.substring(5).trim();
        }
        trimmed = trimmed.replaceAll("^['\"]|['\"]$", "");

        Map<String, Object> overrides = new HashMap<>();
        if (trimmed.startsWith("postgres://") || trimmed.startsWith("postgresql://")) {
            String normalized = trimmed.replaceFirst("^postgres(ql)?://", "http://");
            URI uri = URI.create(normalized);
            String host = uri.getHost();
            int port = uri.getPort();
            String path = uri.getPath();
            String query = uri.getRawQuery();
            String cleanedQuery = cleanQuery(query);
            String jdbc = "jdbc:postgresql://" + host + (port > 0 ? ":" + port : "") + path
                    + (cleanedQuery.isBlank() ? "?sslmode=require" : "?" + cleanedQuery);
            overrides.put("spring.datasource.url", jdbc);
            overrides.put("spring.datasource.driver-class-name", "org.postgresql.Driver");
            if (uri.getUserInfo() != null && uri.getUserInfo().contains(":")) {
                String[] parts = uri.getUserInfo().split(":", 2);
                overrides.put("spring.datasource.username", parts[0]);
                overrides.put("spring.datasource.password", parts[1]);
            }
        } else if (trimmed.startsWith("jdbc:postgresql://")) {
            overrides.put("spring.datasource.url", trimmed);
            overrides.put("spring.datasource.driver-class-name", "org.postgresql.Driver");
        }

        if (!overrides.isEmpty()) {
            environment.getPropertySources().addFirst(new MapPropertySource("neonDatasourceOverrides", overrides));
        }
    }

    private String cleanQuery(String query) {
        if (query == null || query.isBlank()) return "";
        String[] params = query.split("&");
        StringBuilder sb = new StringBuilder();
        for (String p : params) {
            if (p.isBlank() || p.startsWith("channel_binding=")) continue;
            if (!sb.isEmpty()) sb.append('&');
            sb.append(p);
        }
        return sb.toString();
    }

    private String firstNonBlank(String a, String b) {
        if (a != null && !a.isBlank()) return a;
        if (b != null && !b.isBlank()) return b;
        return null;
    }
}
