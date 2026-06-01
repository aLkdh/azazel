package com.azazel.repository;

import com.azazel.domain.entity.Asset;
import com.azazel.domain.enums.AssetType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AssetRepository extends JpaRepository<Asset, Long> {
    List<Asset> findByProjectId(Long projectId);
    List<Asset> findByProjectIdAndType(Long projectId, AssetType type);
}
