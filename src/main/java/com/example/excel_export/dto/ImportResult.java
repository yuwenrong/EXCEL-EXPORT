package com.example.excel_export.dto;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 导入结果DTO
 */
public class ImportResult {
    
    /**
     * 导入日志ID
     */
    private Long logId;
    
    /**
     * 导入状态：PROCESSING-处理中，SUCCESS-成功，FAILED-失败，PARTIAL_SUCCESS-部分成功
     */
    private String status;
    
    /**
     * 总记录数
     */
    private Integer totalRecords;
    
    /**
     * 成功记录数
     */
    private Integer successRecords;
    
    /**
     * 失败记录数
     */
    private Integer failedRecords;
    
    /**
     * 错误信息
     */
    private String errorMessage;
    
    /**
     * 错误文件下载URL（如果有）
     */
    private String errorFileUrl;
    
    /**
     * 处理耗时（毫秒）
     */
    private Long durationMs;
    
    /**
     * 处理时间
     */
    private LocalDateTime processTime;
    
    /**
     * 失败的记录详情
     */
    private List<FailedRecord> failedRecordsDetail;
    
    // Constructors
    public ImportResult() {}
    
    public ImportResult(Long logId, String status, Integer totalRecords, 
                     Integer successRecords, Integer failedRecords) {
        this.logId = logId;
        this.status = status;
        this.totalRecords = totalRecords;
        this.successRecords = successRecords;
        this.failedRecords = failedRecords;
        this.processTime = LocalDateTime.now();
    }
    
    // Getters and Setters
    public Long getLogId() { return logId; }
    public void setLogId(Long logId) { this.logId = logId; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public Integer getTotalRecords() { return totalRecords; }
    public void setTotalRecords(Integer totalRecords) { this.totalRecords = totalRecords; }
    
    public Integer getSuccessRecords() { return successRecords; }
    public void setSuccessRecords(Integer successRecords) { this.successRecords = successRecords; }
    
    public Integer getFailedRecords() { return failedRecords; }
    public void setFailedRecords(Integer failedRecords) { this.failedRecords = failedRecords; }
    
    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
    
    public String getErrorFileUrl() { return errorFileUrl; }
    public void setErrorFileUrl(String errorFileUrl) { this.errorFileUrl = errorFileUrl; }
    
    public Long getDurationMs() { return durationMs; }
    public void setDurationMs(Long durationMs) { this.durationMs = durationMs; }
    
    public LocalDateTime getProcessTime() { return processTime; }
    public void setProcessTime(LocalDateTime processTime) { this.processTime = processTime; }
    
    public List<FailedRecord> getFailedRecordsDetail() { return failedRecordsDetail; }
    public void setFailedRecordsDetail(List<FailedRecord> failedRecordsDetail) { this.failedRecordsDetail = failedRecordsDetail; }
    
    /**
     * 失败记录详情类
     */
    public static class FailedRecord {
        private Integer rowNumber;
        private String data;
        private String errorMessage;
        private String errorCode;
        
        public FailedRecord(Integer rowNumber, String data, String errorMessage, String errorCode) {
            this.rowNumber = rowNumber;
            this.data = data;
            this.errorMessage = errorMessage;
            this.errorCode = errorCode;
        }
        
        // Getters and Setters
        public Integer getRowNumber() { return rowNumber; }
        public void setRowNumber(Integer rowNumber) { this.rowNumber = rowNumber; }
        
        public String getData() { return data; }
        public void setData(String data) { this.data = data; }
        
        public String getErrorMessage() { return errorMessage; }
        public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
        
        public String getErrorCode() { return errorCode; }
        public void setErrorCode(String errorCode) { this.errorCode = errorCode; }
    }
}