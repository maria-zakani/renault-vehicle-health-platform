package com.renault.vehicleanalysis.dto;

import java.util.List;

public record RecallCampaignResponse(
        String vin,
        List<RecallCampaign> campaigns
) {
}
