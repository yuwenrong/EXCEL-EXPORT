package com.example.excel_export.entity;

import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name = "export_config")
public class ExportConfig {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "entity_name")
    private String entityName;
    
    @Column(name = "table_name")
    private String tableName;
    
    @ElementCollection
    @CollectionTable(name = "export_config_fields", joinColumns = @JoinColumn(name = "config_id"))
    @Column(name = "field_name")
    private List<String> fields;
    
    @Column(name = "description")
    private String description;
    
    @Column(name = "is_active")
    private Boolean isActive = true;
    
    // Constructors
    public ExportConfig() {}
    
    public ExportConfig(String entityName, String tableName, List<String> fields, String description) {
        this.entityName = entityName;
        this.tableName = tableName;
        this.fields = fields;
        this.description = description;
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getEntityName() { return entityName; }
    public void setEntityName(String entityName) { this.entityName = entityName; }
    
    public String getTableName() { return tableName; }
    public void setTableName(String tableName) { this.tableName = tableName; }
    
    public List<String> getFields() { return fields; }
    public void setFields(List<String> fields) { this.fields = fields; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }
}