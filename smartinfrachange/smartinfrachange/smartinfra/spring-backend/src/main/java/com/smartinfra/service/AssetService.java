package com.smartinfra.service;

import com.smartinfra.dto.AssetDTO;

import java.util.List;

public interface AssetService {
    List<AssetDTO.Response> list(String zone, String type);
    AssetDTO.Response getByAssetId(String assetId);
    AssetDTO.Response create(AssetDTO.CreateRequest request, String userEmail, String userId);
    AssetDTO.Response update(String assetId, AssetDTO.UpdateRequest request, String userEmail, String userId);
    void delete(String assetId, String userEmail, String userId);
}
