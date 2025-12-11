package com.example.excel_export.entity;

import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name = "export_template")
public class ExportTemplate {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "template_name", unique = true)
    private String templateName;
    
    @Column(name = "template_code", unique = true)
    private String templateCode;
    
    @Column(name = "entity_class")
    private String entityClass;
    
    @Column(name = "description")
    private String description;
    
    @ElementCollection
    @CollectionTable(name = "template_fields", joinColumns = @JoinColumn(name = "template_id"))
    @Column(name = "field_config")
    private List<String> fields;
    
    @Column(name = "is_active")
    private Boolean isActive = true;
    
    @Column(name = "create_time")
    private java.time.LocalDateTime createTime;
    
    @Column(name = "update_time")
    private java.time.LocalDateTime updateTime;
    
    // Constructors
    public ExportTemplate() {
        this.createTime = java.time.LocalDateTime.now();
        this.updateTime = java.time.LocalDateTime.now();
    }
    
    public ExportTemplate(String templateName, String templateCode, String entityClass, List<String> fields, String description) {
        this.templateName = templateName;
        this.templateCode = templateCode;
        this.entityClass = entityClass;
        this.fields = fields;
        this.description = description;
        this.createTime = java.time.LocalDateTime.now();
        this.updateTime = java.time.LocalDateTime.now();
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getTemplateName() { return templateName; }
    public void setTemplateName(String templateName) { this.templateName = templateName; }
    
    public String getTemplateCode() { return templateCode; }
    public void setTemplateCode(String templateCode) { this.templateCode = templateCode; }
    
    public String getEntityClass() { return entityClass; }
    public void setEntityClass(String entityClass) { this.entityClass = entityClass; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public List<String> getFields() { return fields; }
    public void setFields(List<String> fields) { this.fields = fields; }
    
    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }
    
    public java.time.LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(java.time.LocalDateTime createTime) { this.createTime = createTime; }
    
    public java.time.LocalDateTime getUpdateTime() { return updateTime; }
    public void setUpdateTime(java.time.LocalDateTime updateTime) { this.updateTime = updateTime; }
}