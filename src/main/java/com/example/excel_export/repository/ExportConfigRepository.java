package com.example.excel_export.repository;

import com.example.excel_export.entity.ExportConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ExportConfigRepository extends JpaRepository<ExportConfig, Long> {
    
    List<ExportConfig> findByEntityName(String entityName);
    
    List<ExportConfig> findByIsActive(Boolean isActive);
    
    Optional<ExportConfig> findByEntityNameAndIsActive(String entityName, Boolean isActive);
}