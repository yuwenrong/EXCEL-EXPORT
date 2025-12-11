package com.example.excel_export.service;

import com.example.excel_export.entity.ExportConfig;
import com.example.excel_export.repository.ExportConfigRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ExportConfigService {
    
    @Autowired
    private ExportConfigRepository exportConfigRepository;
    
    public List<ExportConfig> getAllConfigs() {
        return exportConfigRepository.findAll();
    }
    
    public List<ExportConfig> getActiveConfigs() {
        return exportConfigRepository.findByIsActive(true);
    }
    
    public ExportConfig getConfigById(Long id) {
        return exportConfigRepository.findById(id).orElse(null);
    }
    
    public ExportConfig getConfigByEntityName(String entityName) {
        Optional<ExportConfig> config = exportConfigRepository.findByEntityNameAndIsActive(entityName, true);
        return config.orElse(null);
    }
    
    public ExportConfig saveConfig(ExportConfig config) {
        return exportConfigRepository.save(config);
    }
    
    public void deleteConfig(Long id) {
        exportConfigRepository.deleteById(id);
    }
    
    public ExportConfig updateConfig(Long id, ExportConfig config) {
        ExportConfig existingConfig = exportConfigRepository.findById(id).orElse(null);
        if (existingConfig != null) {
            existingConfig.setEntityName(config.getEntityName());
            existingConfig.setTableName(config.getTableName());
            existingConfig.setFields(config.getFields());
            existingConfig.setDescription(config.getDescription());
            existingConfig.setIsActive(config.getIsActive());
            return exportConfigRepository.save(existingConfig);
        }
        return null;
    }
}