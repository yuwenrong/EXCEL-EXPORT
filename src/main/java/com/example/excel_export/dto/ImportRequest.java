package com.example.excel_export.dto;

/**
 * 导入请求DTO
 */
public class ImportRequest {
    
    /**
     * 模板代码
     */
    private String templateCode;
    
    /**
     * 导入方式：SYNC-同步，ASYNC-异步
     */
    private String importMode = "SYNC";
    
    /**
     * 是否跳过错误记录继续导入
     */
    private Boolean skipErrors = true;
    
    /**
     * 批量处理大小（每批处理多少条记录）
     */
    private Integer batchSize = 1000;
    
    /**
     * 创建者（可选，用于记录）
     */
    private String createdBy;
    
    // Constructors
    public ImportRequest() {}
    
    public ImportRequest(String templateCode, String importMode) {
        this.templateCode = templateCode;
        this.importMode = importMode;
    }
    
    // Getters and Setters
    public String getTemplateCode() { return templateCode; }
    public void setTemplateCode(String templateCode) { this.templateCode = templateCode; }
    
    public String getImportMode() { return importMode; }
    public void setImportMode(String importMode) { this.importMode = importMode; }
    
    public Boolean getSkipErrors() { return skipErrors; }
    public void setSkipErrors(Boolean skipErrors) { this.skipErrors = skipErrors; }
    
    public Integer getBatchSize() { return batchSize; }
    public void setBatchSize(Integer batchSize) { this.batchSize = batchSize; }
    
    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }
}