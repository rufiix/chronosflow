package com.chronosflow.query.api.document;

import com.chronosflow.common.dto.EnrichedEventDTO;
import org.springframework.data.annotation.Id;
import com.chronosflow.common.dto.EnrichedEventDTO;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;
import java.time.Instant;
import java.util.Map;

@Data
@Document(indexName = "enriched-events")
public class EnrichedEventDocument {

    @Id
    private String eventId;
    private String userId;
    private String targetUrl;
    private Instant timestamp;
    private Map<String, String> attributes;
    private EnrichedEventDTO.Geolocation geolocation;
    private EnrichedEventDTO.ParsedUserAgent parsedUserAgent;
}
