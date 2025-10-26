package com.chronosflow.common.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EnrichedEventDTO {

    private String eventId;
    private String userId;
    private String targetUrl;
    private String ipAddress;
    private Instant timestamp;
    private Map<String, String> attributes;

    // Enriched Fields
    private Geolocation geolocation;
    private ParsedUserAgent parsedUserAgent;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Geolocation {
        private String country;
        private String city;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ParsedUserAgent {
        private String browser;
        private String os;
        private String device;
    }
}
