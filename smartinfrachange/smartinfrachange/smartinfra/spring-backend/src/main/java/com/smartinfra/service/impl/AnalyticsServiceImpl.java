package com.smartinfra.service.impl;

import com.smartinfra.model.Complaint;
import com.smartinfra.model.InfrastructureAsset;
import com.smartinfra.dto.AnalyticsDTO;
import com.smartinfra.repository.ComplaintRepository;
import com.smartinfra.repository.InfrastructureAssetRepository;
import com.smartinfra.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AnalyticsServiceImpl implements AnalyticsService {

    private final InfrastructureAssetRepository assetRepository;
    private final ComplaintRepository complaintRepository;

    @Override
    public AnalyticsDTO dashboard() {
        // Replicates analyticsController.js dashboard() exactly
        List<InfrastructureAsset> assets = assetRepository.findAll();
        List<Complaint> complaints = complaintRepository.findAll();

        int totalAssets = assets.size();
        int good = 0, moderate = 0, poor = 0;
        int highPriority = 0;

        for (InfrastructureAsset asset : assets) {
            if ("Good".equals(asset.getCondition())) good++;
            else if ("Moderate".equals(asset.getCondition())) moderate++;
            else if ("Poor".equals(asset.getCondition())) poor++;

            if ("High".equals(asset.getPriorityLevel())) highPriority++;
        }

        int cityHealthIndex = totalAssets > 0 ? Math.round((float) good / totalAssets * 100) : 0;

        long pendingComplaints = complaints.stream()
                .filter(c -> "Pending".equals(c.getStatus()))
                .count();

        AnalyticsDTO.ConditionBreakdown breakdown = new AnalyticsDTO.ConditionBreakdown(good, moderate, poor);

        return new AnalyticsDTO(
            totalAssets,
            breakdown,
            complaints.size(),
            highPriority,
            cityHealthIndex,
            (int) pendingComplaints
        );
    }
}
