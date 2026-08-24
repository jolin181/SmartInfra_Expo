package com.smartinfra.dto;

import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

/**
 * Response shape for GET /api/analytics/dashboard and GET /api/dashboard/stats.
 * Matches the analyticsController.js dashboard() response exactly.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AnalyticsDTO {

    private int totalAssets;
    private ConditionBreakdown assetsByCondition;
    private int totalComplaints;
    private int highPriorityAssetCount;
    private int cityHealthIndex;
    private int pendingComplaints;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ConditionBreakdown {
        private int Good;
        private int Moderate;
        private int Poor;
    }
}
