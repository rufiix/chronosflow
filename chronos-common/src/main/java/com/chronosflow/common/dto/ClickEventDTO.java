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
public class ClickEventDTO {

    private String eventId = UUID.randomUUID().toString();
    private String userId;
    private String targetUrl;
    private String userAgent;
    private String ipAddress;
    private Instant timestamp = Instant.now();
    private Map<String, String> attributes;

}
