package com.example.excel_export.dto;

import java.util.List;
import java.util.Map;

/**
 * 通用导出请求DTO
 * 支持任意实体的动态字段导出
 * 支持基于模板的字段过滤导出
 */
public class DynamicExportRequest {
    
    /**
     * 模板代码（可选）
     * 如果提供，将基于模板进行导出，并支持字段过滤
     * 例如：USER_BASIC
     */
    private String templateCode;
    
    /**
     * 实体类全限定名
     * 当templateCode为空时必填
     * 例如：com.example.excel_export.entity.User
     */
    private String entityClass;
    
    /**
     * 导出字段列表（可选）
     * 当templateCode提供时，将作为模板字段的过滤器，只导出模板中存在的且在此列表中的字段
     * 当templateCode为空时，作为实体字段的完整列表
     * 例如：["username", "age", "salary"]
     */
    private List<String> fields;
    
    /**
     * 查询条件
     * key为字段名，value为条件值
     * 例如：{"username": "张", "department": "技术部"}
     */
    private Map<String, Object> conditions;
    
    /**
     * 文件名（可选）
     * 如果不提供，将使用实体类名作为文件名
     */
    private String fileName;
    
    /**
     * 导出描述（可选）
     */
    private String description;
    
    // Constructors
    public DynamicExportRequest() {}
    
    public DynamicExportRequest(String entityClass, List<String> fields, Map<String, Object> conditions) {
        this.entityClass = entityClass;
        this.fields = fields;
        this.conditions = conditions;
    }
    
    public DynamicExportRequest(String templateCode, String entityClass, List<String> fields, Map<String, Object> conditions) {
        this.templateCode = templateCode;
        this.entityClass = entityClass;
        this.fields = fields;
        this.conditions = conditions;
    }
    
    // Getters and Setters
    public String getTemplateCode() {
        return templateCode;
    }
    
    public void setTemplateCode(String templateCode) {
        this.templateCode = templateCode;
    }
    
    public String getEntityClass() {
        return entityClass;
    }
    
    public void setEntityClass(String entityClass) {
        this.entityClass = entityClass;
    }
    
    public List<String> getFields() {
        return fields;
    }
    
    public void setFields(List<String> fields) {
        this.fields = fields;
    }
    
    public Map<String, Object> getConditions() {
        return conditions;
    }
    
    public void setConditions(Map<String, Object> conditions) {
        this.conditions = conditions;
    }
    
    public String getFileName() {
        return fileName;
    }
    
    public void setFileName(String fileName) {
        this.fileName = fileName;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
}