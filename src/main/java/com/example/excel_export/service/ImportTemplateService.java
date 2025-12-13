package com.example.excel_export.service;

import com.example.excel_export.entity.ImportTemplate;
import com.example.excel_export.repository.ImportTemplateRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 导入模板服务
 */
@Service
public class ImportTemplateService {
    
    @Autowired
    private ImportTemplateRepository templateRepository;
    
    /**
     * 初始化示例导入模板
     */
    public void initializeSampleTemplates() {
        // 用户基本信息导入模板
        ImportTemplate userBasicTemplate = createUserBasicTemplate();
        
        // 用户完整信息导入模板
        ImportTemplate userFullTemplate = createUserFullTemplate();
        
        // 用户薪资信息导入模板
        ImportTemplate userSalaryTemplate = createUserSalaryTemplate();
        
        // 保存模板（如果不存在的话）
        saveTemplateIfNotExists(userBasicTemplate);
        saveTemplateIfNotExists(userFullTemplate);
        saveTemplateIfNotExists(userSalaryTemplate);
    }
    
    /**
     * 用户基本信息导入模板
     */
    private ImportTemplate createUserBasicTemplate() {
        List<String> requiredFields = List.of("username", "email", "age", "department");
        List<String> optionalFields = List.of("phone", "address");
        
        Map<String, String> fieldMapping = new HashMap<>();
        fieldMapping.put("姓名", "username");
        fieldMapping.put("邮箱", "email");
        fieldMapping.put("年龄", "age");
        fieldMapping.put("部门", "department");
        fieldMapping.put("电话", "phone");
        fieldMapping.put("地址", "address");
        
        Map<String, String> validationRules = new HashMap<>();
        validationRules.put("age", "min:18,max:65");
        validationRules.put("username", "no_numbers");
        
        return new ImportTemplate(
                "用户基本信息导入",
                "USER_BASIC",
                "com.example.excel_export.entity.User",
                requiredFields,
                optionalFields,
                fieldMapping,
                validationRules,
                "用户基本信息导入模板，包含基本字段和基础校验"
        );
    }
    
    /**
     * 用户完整信息导入模板
     */
    private ImportTemplate createUserFullTemplate() {
        List<String> requiredFields = List.of("username", "email", "phone", "age", "department");
        List<String> optionalFields = List.of("address", "salary");
        
        Map<String, String> fieldMapping = new HashMap<>();
        fieldMapping.put("用户名", "username");
        fieldMapping.put("电子邮件", "email");
        fieldMapping.put("手机号码", "phone");
        fieldMapping.put("年龄", "age");
        fieldMapping.put("部门", "department");
        fieldMapping.put("居住地址", "address");
        fieldMapping.put("薪资", "salary");
        
        Map<String, String> validationRules = new HashMap<>();
        validationRules.put("age", "min:22,max:60");
        validationRules.put("salary", "min:3000,max:50000");
        validationRules.put("phone", "required");
        validationRules.put("email", "company_email");
        
        return new ImportTemplate(
                "用户完整信息导入",
                "USER_FULL",
                "com.example.excel_export.entity.User",
                requiredFields,
                optionalFields,
                fieldMapping,
                validationRules,
                "用户完整信息导入模板，包含所有字段和严格校验"
        );
    }
    
    /**
     * 用户薪资信息导入模板
     */
    private ImportTemplate createUserSalaryTemplate() {
        List<String> requiredFields = List.of("username", "department", "salary");
        List<String> optionalFields = List.of("email");
        
        Map<String, String> fieldMapping = new HashMap<>();
        fieldMapping.put("姓名", "username");
        fieldMapping.put("部门", "department");
        fieldMapping.put("基本工资", "salary");
        fieldMapping.put("邮箱地址", "email");
        
        Map<String, String> validationRules = new HashMap<>();
        validationRules.put("salary", "min:5000,max:100000");
        validationRules.put("department", "required");
        
        return new ImportTemplate(
                "用户薪资信息导入",
                "USER_SALARY",
                "com.example.excel_export.entity.User",
                requiredFields,
                optionalFields,
                fieldMapping,
                validationRules,
                "用户薪资信息导入模板，专注于薪资相关字段"
        );
    }
    
    /**
     * 如果模板不存在则保存
     */
    private void saveTemplateIfNotExists(ImportTemplate template) {
        if (!templateRepository.existsByTemplateCode(template.getTemplateCode())) {
            templateRepository.save(template);
        }
    }
    
    /**
     * 获取所有导入模板
     */
    public List<ImportTemplate> getAllTemplates() {
        return templateRepository.findByIsActive(true);
    }
    
    /**
     * 根据模板代码获取模板
     */
    public ImportTemplate getTemplateByCode(String templateCode) {
        return templateRepository.findByTemplateCodeAndIsActive(templateCode, true).orElse(null);
    }
    
    /**
     * 创建或更新模板
     */
    public ImportTemplate saveOrUpdateTemplate(ImportTemplate template) {
        ImportTemplate existing = templateRepository.findByTemplateCodeAndIsActive(template.getTemplateCode(), true).orElse(null);
        
        if (existing != null) {
            // 更新现有模板
            existing.setTemplateName(template.getTemplateName());
            existing.setEntityClass(template.getEntityClass());
            existing.setRequiredFields(template.getRequiredFields());
            existing.setOptionalFields(template.getOptionalFields());
            existing.setFieldMapping(template.getFieldMapping());
            existing.setValidationRules(template.getValidationRules());
            existing.setDescription(template.getDescription());
            existing.setUpdateTime(java.time.LocalDateTime.now());
            return templateRepository.save(existing);
        } else {
            // 创建新模板
            return templateRepository.save(template);
        }
    }
    
    /**
     * 删除模板（逻辑删除）
     */
    public void deleteTemplate(String templateCode) {
        ImportTemplate template = templateRepository.findByTemplateCodeAndIsActive(templateCode, true).orElse(null);
        if (template != null) {
            template.setIsActive(false);
            template.setUpdateTime(java.time.LocalDateTime.now());
            templateRepository.save(template);
        }
    }
}