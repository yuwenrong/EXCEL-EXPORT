package com.example.excel_export.repository;

import com.example.excel_export.entity.ImportTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ImportTemplateRepository extends JpaRepository<ImportTemplate, Long> {
    
    /**
     * 根据模板代码查询活跃的模板
     */
    Optional<ImportTemplate> findByTemplateCodeAndIsActive(String templateCode, Boolean isActive);
    
    /**
     * 查询所有活跃的模板
     */
    List<ImportTemplate> findByIsActive(Boolean isActive);
    
    /**
     * 根据实体类查询活跃的模板
     */
    List<ImportTemplate> findByEntityClassAndIsActive(String entityClass, Boolean isActive);
    
    /**
     * 检查模板代码是否存在
     */
    boolean existsByTemplateCode(String templateCode);
    
    /**
     * 检查模板名称是否存在
     */
    boolean existsByTemplateName(String templateName);
}