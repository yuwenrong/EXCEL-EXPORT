package com.example.excel_export.validator;

import java.util.Map;

/**
 * 数据校验器接口
 * 用于校验导入数据的正确性
 */
public interface DataValidator<T> {
    
    /**
     * 校验单行数据的正确性
     * @param data 数据对象
     * @param rowData 原始行数据（Map格式，包含Excel中的原始值）
     * @param template 导入模板配置
     * @return 校验结果
     */
    ValidationResult validate(T data, Map<String, Object> rowData, com.example.excel_export.entity.ImportTemplate template);
    
    /**
     * 获取支持的实体类型
     * @return 实体Class
     */
    Class<T> getSupportedEntityClass();
    
    /**
     * 校验结果类
     */
    class ValidationResult {
        private boolean valid;
        private String errorMessage;
        private String errorCode;
        
        public ValidationResult(boolean valid, String errorMessage, String errorCode) {
            this.valid = valid;
            this.errorMessage = errorMessage;
            this.errorCode = errorCode;
        }
        
        public ValidationResult(boolean valid, String errorMessage) {
            this(valid, errorMessage, null);
        }
        
        public static ValidationResult success() {
            return new ValidationResult(true, null);
        }
        
        public static ValidationResult error(String errorMessage) {
            return new ValidationResult(false, errorMessage);
        }
        
        public static ValidationResult error(String errorMessage, String errorCode) {
            return new ValidationResult(false, errorMessage, errorCode);
        }
        
        // Getters
        public boolean isValid() { return valid; }
        public String getErrorMessage() { return errorMessage; }
        public String getErrorCode() { return errorCode; }
    }
}