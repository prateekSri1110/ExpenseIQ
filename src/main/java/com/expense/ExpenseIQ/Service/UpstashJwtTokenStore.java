package com.expense.ExpenseIQ.Service;

import com.expense.ExpenseIQ.Config.UpstashRedisProperties;
import org.springframework.context.annotation.Profile;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Service
@Profile("upstash")
public class UpstashJwtTokenStore implements JwtTokenStore {

    private final RestClient restClient;
    private final String keyPrefix;

    public UpstashJwtTokenStore(UpstashRedisProperties properties) {
        String url = unquote(properties.getUrl());
        String token = normalizeToken(properties.getToken());
        if (url == null || url.isBlank() || token == null || token.isBlank()) {
            throw new IllegalStateException(
                    "Configure UPSTASH_REDIS_REST_URL and UPSTASH_REDIS_REST_TOKEN to manage JWT sessions.");
        }
        if (properties.getKeyPrefix() == null || properties.getKeyPrefix().isBlank()) {
            throw new IllegalStateException("app.upstash.redis.key-prefix must not be blank.");
        }
        this.restClient = RestClient.builder()
                .baseUrl(url)
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .build();
        this.keyPrefix = properties.getKeyPrefix();
    }

    private String unquote(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        if (trimmed.length() >= 2
                && ((trimmed.startsWith("\"") && trimmed.endsWith("\""))
                || (trimmed.startsWith("'") && trimmed.endsWith("'")))) {
            return trimmed.substring(1, trimmed.length() - 1).trim();
        }
        return trimmed;
    }

    private String normalizeToken(String value) {
        String token = unquote(value);
        if (token != null && token.regionMatches(true, 0, "Bearer ", 0, "Bearer ".length())) {
            return token.substring("Bearer ".length()).trim();
        }
        return token;
    }

    @Override
    public void store(String tokenId, long ttlSeconds) {
        Object result = execute(List.of("SET", key(tokenId), "active", "EX", Long.toString(ttlSeconds)));
        if (!"OK".equals(result)) {
            throw new IllegalStateException("Upstash Redis did not confirm JWT session storage.");
        }
    }

    @Override
    public boolean contains(String tokenId) {
        Object result = execute(List.of("EXISTS", key(tokenId)));
        if (!(result instanceof Number count)) {
            throw new IllegalStateException("Upstash Redis returned an invalid JWT session status.");
        }
        return count.intValue() == 1;
    }

    @Override
    public void delete(String tokenId) {
        Object result = execute(List.of("DEL", key(tokenId)));
        if (!(result instanceof Number)) {
            throw new IllegalStateException("Upstash Redis returned an invalid JWT deletion status.");
        }
    }

    private String key(String tokenId) {
        return keyPrefix + tokenId;
    }

    private Object execute(List<String> command) {
        Map<String, Object> response;
        try {
            response = restClient.post()
                    .body(command)
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {});
        } catch (HttpClientErrorException.Unauthorized exception) {
            throw new IllegalStateException(
                    "Upstash rejected Redis REST credentials. Verify the REST URL and REST token belong to the same database.",
                    exception);
        }
        if (response == null || response.containsKey("error") || !response.containsKey("result")) {
            throw new IllegalStateException("Upstash Redis returned an invalid command response.");
        }
        return response.get("result");
    }
}
