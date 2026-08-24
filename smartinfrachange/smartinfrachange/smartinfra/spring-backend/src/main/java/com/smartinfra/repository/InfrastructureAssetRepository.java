package com.smartinfra.repository;

import com.smartinfra.model.InfrastructureAsset;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InfrastructureAssetRepository extends JpaRepository<InfrastructureAsset, String> {
    Optional<InfrastructureAsset> findByAssetId(String assetId);
    boolean existsByAssetId(String assetId);
    List<InfrastructureAsset> findByZoneContainingIgnoreCase(String zone);
    List<InfrastructureAsset> findByType(String type);
    List<InfrastructureAsset> findByZoneContainingIgnoreCaseAndType(String zone, String type);
}
