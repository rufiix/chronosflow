package com.chronosflow.enricher.service;

import com.chronosflow.common.dto.ClickEventDTO;
import com.chronosflow.common.dto.EnrichedEventDTO;
import com.maxmind.geoip2.DatabaseReader;
import com.maxmind.geoip2.exception.GeoIp2Exception;
import com.maxmind.geoip2.model.CityResponse;
import nl.basjes.parse.useragent.UserAgent;
import nl.basjes.parse.useragent.UserAgentAnalyzer;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.io.File;
import java.io.IOException;
import java.net.InetAddress;

@Service
public class EnrichmentService {

    private DatabaseReader databaseReader;
    private UserAgentAnalyzer userAgentAnalyzer;

    @PostConstruct
    public void init() throws IOException {
        // IMPORTANT: The GeoLite2-City.mmdb file is a placeholder.
        // Download the actual database from MaxMind and place it in src/main/resources/
        File database = new File("src/main/resources/GeoLite2-City.mmdb");
        databaseReader = new DatabaseReader.Builder(database).build();

        userAgentAnalyzer = UserAgentAnalyzer
                .newBuilder()
                .withField(UserAgent.AGENT_NAME_VERSION)
                .withField(UserAgent.OPERATING_SYSTEM_NAME_VERSION)
                .withField(UserAgent.DEVICE_CLASS)
                .build();
    }

    public EnrichedEventDTO enrich(ClickEventDTO event) {
        EnrichedEventDTO enrichedEvent = new EnrichedEventDTO();
        enrichedEvent.setEventId(event.getEventId());
        enrichedEvent.setUserId(event.getUserId());
        enrichedEvent.setTargetUrl(event.getTargetUrl());
        enrichedEvent.setIpAddress(event.getIpAddress());
        enrichedEvent.setTimestamp(event.getTimestamp());
        enrichedEvent.setAttributes(event.getAttributes());

        enrichedEvent.setGeolocation(getGeolocation(event.getIpAddress()));
        enrichedEvent.setParsedUserAgent(parseUserAgent(event.getUserAgent()));

        return enrichedEvent;
    }

    private EnrichedEventDTO.Geolocation getGeolocation(String ipAddress) {
        if (ipAddress == null || ipAddress.isBlank()) {
            return new EnrichedEventDTO.Geolocation("Unknown", "Unknown");
        }
        try {
            InetAddress ip = InetAddress.getByName(ipAddress);
            CityResponse response = databaseReader.city(ip);
            String country = response.getCountry().getName();
            String city = response.getCity().getName();
            return new EnrichedEventDTO.Geolocation(country, city);
        } catch (IOException | GeoIp2Exception e) {
            return new EnrichedEventDTO.Geolocation("Unknown", "Unknown");
        }
    }

    private EnrichedEventDTO.ParsedUserAgent parseUserAgent(String userAgentString) {
        if (userAgentString == null || userAgentString.isBlank()) {
            return new EnrichedEventDTO.ParsedUserAgent("Unknown", "Unknown", "Unknown");
        }
        UserAgent agent = userAgentAnalyzer.parse(userAgentString);
        String browser = agent.getValue(UserAgent.AGENT_NAME_VERSION);
        String os = agent.getValue(UserAgent.OPERATING_SYSTEM_NAME_VERSION);
        String device = agent.getValue(UserAgent.DEVICE_CLASS);
        return new EnrichedEventDTO.ParsedUserAgent(browser, os, device);
    }
}
