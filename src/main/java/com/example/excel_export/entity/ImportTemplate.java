package com.example.excel_export.entity;

import jakarta.persistence.*;
import java.util.List;
import java.util.Map;

/**
 * 导入模板实体
 * 定义不同业务数据的导入模板配置
 */
@Entity
@Table(name = "import_template")
public class ImportTemplate {
    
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
    
    /**
     * 必填字段列表
     */
    @ElementCollection
    @CollectionTable(name = "import_required_fields", joinColumns = @JoinColumn(name = "template_id"))
    @Column(name = "field_name")
    private List<String> requiredFields;
    
    /**
     * 可选字段列表
     */
    @ElementCollection
    @CollectionTable(name = "import_optional_fields", joinColumns = @JoinColumn(name = "template_id"))
    @Column(name = "field_name")
    private List<String> optionalFields;
    
    /**
     * 字段映射关系（Excel列名 -> 实体字段名）
     */
    @ElementCollection
    @CollectionTable(name = "import_field_mapping", joinColumns = @JoinColumn(name = "template_id"))
    @MapKeyColumn(name = "excel_column")
    @Column(name = "entity_field")
    private Map<String, String> fieldMapping;
    
    /**
     * 字段校验规则
     */
    @ElementCollection
    @CollectionTable(name = "import_field_validation", joinColumns = @JoinColumn(name = "template_id"))
    @MapKeyColumn(name = "field_name")
    @Column(name = "validation_rule")
    private Map<String, String> validationRules;
    
    @Column(name = "is_active")
    private Boolean isActive = true;
    
    @Column(name = "create_time")
    private java.time.LocalDateTime createTime;
    
    @Column(name = "update_time")
    private java.time.LocalDateTime updateTime;
    
    // Constructors
    public ImportTemplate() {
        this.createTime = java.time.LocalDateTime.now();
        this.updateTime = java.time.LocalDateTime.now();
    }
    
    public ImportTemplate(String templateName, String templateCode, String entityClass, 
                       List<String> requiredFields, List<String> optionalFields, 
                       Map<String, String> fieldMapping, Map<String, String> validationRules, 
                       String description) {
        this.templateName = templateName;
        this.templateCode = templateCode;
        this.entityClass = entityClass;
        this.requiredFields = requiredFields;
        this.optionalFields = optionalFields;
        this.fieldMapping = fieldMapping;
        this.validationRules = validationRules;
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
    
    public List<String> getRequiredFields() { return requiredFields; }
    public void setRequiredFields(List<String> requiredFields) { this.requiredFields = requiredFields; }
    
    public List<String> getOptionalFields() { return optionalFields; }
    public void setOptionalFields(List<String> optionalFields) { this.optionalFields = optionalFields; }
    
    public Map<String, String> getFieldMapping() { return fieldMapping; }
    public void setFieldMapping(Map<String, String> fieldMapping) { this.fieldMapping = fieldMapping; }
    
    public Map<String, String> getValidationRules() { return validationRules; }
    public void setValidationRules(Map<String, String> validationRules) { this.validationRules = validationRules; }
    
    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }
    
    public java.time.LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(java.time.LocalDateTime createTime) { this.createTime = createTime; }
    
    public java.time.LocalDateTime getUpdateTime() { return updateTime; }
    public void setUpdateTime(java.time.LocalDateTime updateTime) { this.updateTime = updateTime; }
    
    /**
     * 获取所有字段列表（必填+可选）
     */
    public List<String> getAllFields() {
        List<String> allFields = new java.util.ArrayList<>();
        if (requiredFields != null) allFields.addAll(requiredFields);
        if (optionalFields != null) allFields.addAll(optionalFields);
        return allFields;
    }
}