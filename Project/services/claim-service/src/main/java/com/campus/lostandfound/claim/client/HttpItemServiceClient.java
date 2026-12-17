package com.campus.lostandfound.claim.client;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.util.Optional;

/**
 * MySQL-profile inter-service client (claim-service -> item-service over REST,
 * with MySQL fallback for batch status/counts).
 */
@Component
@Profile("mysql")
public class HttpItemServiceClient implements ItemServiceClient {

    private final RestClient restClient;
    private final JdbcTemplate jdbcTemplate;

    public HttpItemServiceClient(
            @Value("${campus.item-service.base-url:http://localhost:8081}") String baseUrl,
            JdbcTemplate jdbcTemplate
    ) {
        this.restClient = RestClient.builder().baseUrl(baseUrl).build();
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Optional<ItemSummary> getFoundItemSummary(String foundId) {
        try {
            JsonNode node = restClient.get()
                    .uri("/api/v1/found-items/{id}", foundId)
                    .header("X-Campus-Role", "SECURITY_DESK")
                    .retrieve()
                    .body(JsonNode.class);
            if (node == null) return Optional.empty();
            return Optional.of(new ItemSummary(
                    node.get("id").asText(),
                    node.get("title").asText(),
                    node.get("status").asText(),
                    node.get("custodyLockerId").asText()
            ));
        } catch (HttpClientErrorException.NotFound ex) {
            return Optional.empty();
        }
    }

    @Override
    public void updateItemStatus(String foundId, String newStatus) {
        jdbcTemplate.update("UPDATE found_item SET status = ? WHERE found_id = ?", newStatus, foundId);
    }

    @Override
    public long countTotalFoundItems() {
        try {
            JsonNode page = restClient.get()
                    .uri("/api/v1/found-items?page=0&size=1")
                    .retrieve()
                    .body(JsonNode.class);
            if (page != null && page.has("totalElements")) {
                return page.get("totalElements").asLong();
            }
        } catch (Exception ignored) {
            // Fall back to direct MySQL count if item-service is not running
        }
        Long count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM found_item", Long.class);
        return count == null ? 0L : count;
    }
}
