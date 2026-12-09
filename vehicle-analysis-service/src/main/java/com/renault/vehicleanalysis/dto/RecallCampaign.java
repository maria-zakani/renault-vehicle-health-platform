package com.renault.vehicleanalysis.dto;

public record RecallCampaign(
        String campaignId,
        String description,
        String severity,
        boolean active
) {
}
