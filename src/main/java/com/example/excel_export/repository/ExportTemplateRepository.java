package com.example.excel_export.repository;

import com.example.excel_export.entity.ExportTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ExportTemplateRepository extends JpaRepository<ExportTemplate, Long> {
    
    Optional<ExportTemplate> findByTemplateCodeAndIsActive(String templateCode, Boolean isActive);
    
    List<ExportTemplate> findByIsActive(Boolean isActive);
    
    List<ExportTemplate> findByEntityClassAndIsActive(String entityClass, Boolean isActive);
    
    boolean existsByTemplateCode(String templateCode);
}