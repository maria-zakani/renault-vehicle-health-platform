package com.renault.vehicleanalysis.service;

import com.renault.vehicleanalysis.dto.RecallCampaignResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class RecallCampaignClient {

    private final RestClient restClient;

    public RecallCampaignClient(
            @Value("${recall-api.base-url}") String baseUrl) {

        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .build();
    }

    public RecallCampaignResponse getCampaigns(String vin) {

        return restClient.get()
                .uri("/api/v1/recalls/{vin}", vin)
                .retrieve()
                .body(RecallCampaignResponse.class);
    }
}
