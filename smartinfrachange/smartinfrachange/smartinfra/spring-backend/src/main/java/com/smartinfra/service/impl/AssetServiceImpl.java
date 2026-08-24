package com.smartinfra.service.impl;

import com.smartinfra.model.InfrastructureAsset;
import com.smartinfra.dto.AssetDTO;
import com.smartinfra.exception.AppException;
import com.smartinfra.repository.InfrastructureAssetRepository;
import com.smartinfra.service.AssetService;
import com.smartinfra.util.AuditUtil;
import com.smartinfra.util.PriorityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.dao.DataIntegrityViolationException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AssetServiceImpl implements AssetService {

    private final InfrastructureAssetRepository assetRepository;
    private final AuditUtil auditUtil;
    private final EntityManager entityManager;

    @Override
    public List<AssetDTO.Response> list(String zone, String type) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<InfrastructureAsset> cq = cb.createQuery(InfrastructureAsset.class);
        Root<InfrastructureAsset> root = cq.from(InfrastructureAsset.class);
        List<Predicate> predicates = new ArrayList<>();

        if (zone != null && !zone.isBlank()) {
            predicates.add(cb.equal(root.get("zone"), zone));
        }
        if (type != null && !type.isBlank()) {
            predicates.add(cb.equal(root.get("type"), type));
        }

        cq.where(predicates.toArray(new Predicate[0]));
        cq.orderBy(cb.desc(root.get("createdAt")));

        return entityManager.createQuery(cq).getResultList()
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public AssetDTO.Response getByAssetId(String assetId) {
        InfrastructureAsset asset = assetRepository.findByAssetId(assetId)
                .orElseThrow(() -> AppException.notFound("Asset not found"));
        return toResponse(asset);
    }

    @Override
    public AssetDTO.Response create(AssetDTO.CreateRequest request, String userEmail, String userId) {
        if (assetRepository.existsByAssetId(request.getAssetId())) {
            throw AppException.badRequest("assetId already exists");
        }

        InfrastructureAsset asset = new InfrastructureAsset();
        asset.setAssetId(request.getAssetId().trim());
        asset.setType(request.getType());
        asset.setLocation(request.getLocation().trim());
        asset.setZone(request.getZone().trim());
        asset.setLatitude(request.getLatitude());
        asset.setLongitude(request.getLongitude());
        asset.setCondition(request.getCondition());
        asset.setLastMaintenanceDate(request.getLastMaintenanceDate());
        asset.setStatus(request.getStatus());
        asset.setComplaintCount(0);

        // Compute priority (replicates pre('save') hook in InfrastructureAsset.js)
        int score = PriorityUtil.computeScore(asset.getCondition(), asset.getComplaintCount());
        asset.setPriorityScore(score);
        asset.setPriorityLevel(PriorityUtil.computeLevel(score));

        try {
            asset = assetRepository.save(asset);
        } catch (DataIntegrityViolationException e) {
            throw AppException.badRequest("assetId already exists");
        }

        auditUtil.logAction("Asset created", userEmail, userId,
                Map.of("assetId", asset.getAssetId()));

        return toResponse(asset);
    }

    @Override
    public AssetDTO.Response update(String assetId, AssetDTO.UpdateRequest request,
                                     String userEmail, String userId) {
        InfrastructureAsset asset = assetRepository.findByAssetId(assetId)
                .orElseThrow(() -> AppException.notFound("Asset not found"));

        // Only update fields that are present in request (replicates Object.assign in Node)
        if (request.getLatitude() != null) asset.setLatitude(request.getLatitude());
        if (request.getLongitude() != null) asset.setLongitude(request.getLongitude());
        if (request.getCondition() != null) asset.setCondition(request.getCondition());
        if (request.getLastMaintenanceDate() != null) asset.setLastMaintenanceDate(request.getLastMaintenanceDate());
        if (request.getStatus() != null) asset.setStatus(request.getStatus());

        // Recompute priority on every save (replicates pre('save') hook)
        int score = PriorityUtil.computeScore(asset.getCondition(), asset.getComplaintCount());
        asset.setPriorityScore(score);
        asset.setPriorityLevel(PriorityUtil.computeLevel(score));

        asset = assetRepository.save(asset);

        auditUtil.logAction("Asset updated", userEmail, userId,
                Map.of("assetId", asset.getAssetId()));

        return toResponse(asset);
    }

    @Override
    public void delete(String assetId, String userEmail, String userId) {
        InfrastructureAsset asset = assetRepository.findByAssetId(assetId)
                .orElseThrow(() -> AppException.notFound("Asset not found"));

        assetRepository.delete(asset);

        auditUtil.logAction("Asset deleted", userEmail, userId,
                Map.of("assetId", asset.getAssetId()));
    }

    public AssetDTO.Response toResponse(InfrastructureAsset asset) {
        AssetDTO.Response r = new AssetDTO.Response();
        r.setId(asset.getId());
        r.setAssetId(asset.getAssetId());
        r.setType(asset.getType());
        r.setLocation(asset.getLocation());
        r.setZone(asset.getZone());
        r.setLatitude(asset.getLatitude());
        r.setLongitude(asset.getLongitude());
        r.setCondition(asset.getCondition());
        r.setLastMaintenanceDate(asset.getLastMaintenanceDate());
        r.setStatus(asset.getStatus());
        r.setComplaintCount(asset.getComplaintCount());
        r.setPriorityLevel(asset.getPriorityLevel());
        r.setPriorityScore(asset.getPriorityScore());
        r.setCreatedAt(asset.getCreatedAt());
        r.setUpdatedAt(asset.getUpdatedAt());
        return r;
    }
}
