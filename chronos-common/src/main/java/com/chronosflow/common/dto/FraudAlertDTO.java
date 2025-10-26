package com.chronosflow.common.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FraudAlertDTO {

    private String alertId;
    private String trigger; // e.g., "HIGH_FREQUENCY_CLICKS"
    private String subject; // e.g., "ipAddress" or "userId"
    private String subjectValue;
    private int eventCount;
    private Instant windowStart;
    private Instant windowEnd;
    private Instant alertTimestamp = Instant.now();

}
