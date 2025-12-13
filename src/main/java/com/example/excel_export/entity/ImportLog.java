package com.example.excel_export.entity;

import jakarta.persistence.*;

/**
 * 导入日志实体
 * 记录每次导入操作的详细信息，包括成功和失败的数据
 */
@Entity
@Table(name = "import_log")
public class ImportLog {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "template_code")
    private String templateCode;
    
    @Column(name = "template_name")
    private String templateName;
    
    @Column(name = "file_name")
    private String fileName;
    
    @Column(name = "file_path")
    private String filePath;
    
    @Column(name = "file_size")
    private Long fileSize;
    
    /**
     * 导入方式：SYNC-同步，ASYNC-异步
     */
    @Column(name = "import_mode")
    private String importMode;
    
    /**
     * 导入状态：PROCESSING-处理中，SUCCESS-成功，FAILED-失败，PARTIAL_SUCCESS-部分成功
     */
    @Column(name = "import_status")
    private String importStatus;
    
    @Column(name = "total_records")
    private Integer totalRecords;
    
    @Column(name = "success_records")
    private Integer successRecords;
    
    @Column(name = "failed_records")
    private Integer failedRecords;
    
    @Column(name = "error_message")
    private String errorMessage;
    
    /**
     * 错误文件路径（如果有）
     */
    @Column(name = "error_file_path")
    private String errorFilePath;
    
    @Column(name = "start_time")
    private java.time.LocalDateTime startTime;
    
    @Column(name = "end_time")
    private java.time.LocalDateTime endTime;
    
    @Column(name = "duration_ms")
    private Long durationMs;
    
    @Column(name = "created_by")
    private String createdBy;
    
    @Column(name = "create_time")
    private java.time.LocalDateTime createTime;
    
    // Constructors
    public ImportLog() {
        this.createTime = java.time.LocalDateTime.now();
        this.startTime = java.time.LocalDateTime.now();
        this.totalRecords = 0;
        this.successRecords = 0;
        this.failedRecords = 0;
    }
    
    public ImportLog(String templateCode, String templateName, String fileName, 
                   String filePath, Long fileSize, String importMode, String createdBy) {
        this();
        this.templateCode = templateCode;
        this.templateName = templateName;
        this.fileName = fileName;
        this.filePath = filePath;
        this.fileSize = fileSize;
        this.importMode = importMode;
        this.importStatus = "PROCESSING";
        this.createdBy = createdBy;
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getTemplateCode() { return templateCode; }
    public void setTemplateCode(String templateCode) { this.templateCode = templateCode; }
    
    public String getTemplateName() { return templateName; }
    public void setTemplateName(String templateName) { this.templateName = templateName; }
    
    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }
    
    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }
    
    public Long getFileSize() { return fileSize; }
    public void setFileSize(Long fileSize) { this.fileSize = fileSize; }
    
    public String getImportMode() { return importMode; }
    public void setImportMode(String importMode) { this.importMode = importMode; }
    
    public String getImportStatus() { return importStatus; }
    public void setImportStatus(String importStatus) { this.importStatus = importStatus; }
    
    public Integer getTotalRecords() { return totalRecords; }
    public void setTotalRecords(Integer totalRecords) { this.totalRecords = totalRecords; }
    
    public Integer getSuccessRecords() { return successRecords; }
    public void setSuccessRecords(Integer successRecords) { this.successRecords = successRecords; }
    
    public Integer getFailedRecords() { return failedRecords; }
    public void setFailedRecords(Integer failedRecords) { this.failedRecords = failedRecords; }
    
    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
    
    public String getErrorFilePath() { return errorFilePath; }
    public void setErrorFilePath(String errorFilePath) { this.errorFilePath = errorFilePath; }
    
    public java.time.LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(java.time.LocalDateTime startTime) { this.startTime = startTime; }
    
    public java.time.LocalDateTime getEndTime() { return endTime; }
    public void setEndTime(java.time.LocalDateTime endTime) { this.endTime = endTime; }
    
    public Long getDurationMs() { return durationMs; }
    public void setDurationMs(Long durationMs) { this.durationMs = durationMs; }
    
    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }
    
    public java.time.LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(java.time.LocalDateTime createTime) { this.createTime = createTime; }
    
    /**
     * 完成导入
     */
    public void complete(String status, String errorMessage) {
        this.importStatus = status;
        this.errorMessage = errorMessage;
        this.endTime = java.time.LocalDateTime.now();
        if (this.startTime != null && this.endTime != null) {
            this.durationMs = java.time.Duration.between(this.startTime, this.endTime).toMillis();
        }
    }
    
    /**
     * 增加成功记录数
     */
    public void incrementSuccess() {
        this.successRecords++;
        this.totalRecords++;
    }
    
    /**
     * 增加失败记录数
     */
    public void incrementFailed() {
        this.failedRecords++;
        this.totalRecords++;
    }
}