package com.example.excel_export.controller;

import com.example.excel_export.entity.ExportTemplate;
import com.example.excel_export.service.TemplateExportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/template-export")
@CrossOrigin(origins = "*")
public class TemplateExportController {
    
    @Autowired
    private TemplateExportService templateExportService;
    
    /**
     * 根据模板导出数据
     */
    @PostMapping("/export")
    public void exportByTemplate(@RequestBody Map<String, Object> request, 
                               HttpServletResponse response) throws IOException {
        String templateCode = (String) request.get("templateCode");
        @SuppressWarnings("unchecked")
        Map<String, Object> conditions = (Map<String, Object>) request.get("conditions");
        
        templateExportService.exportByTemplate(templateCode, conditions, response);
    }
    
    /**
     * 获取所有导出模板
     */
    @GetMapping("/templates")
    public ResponseEntity<List<ExportTemplate>> getAllTemplates() {
        List<ExportTemplate> templates = templateExportService.getAllActiveTemplates();
        return ResponseEntity.ok(templates);
    }
    
    /**
     * 创建导出模板
     */
    @PostMapping("/templates")
    public ResponseEntity<ExportTemplate> createTemplate(@RequestBody ExportTemplate template) {
        try {
            ExportTemplate created = templateExportService.createTemplate(template);
            return ResponseEntity.ok(created);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    /**
     * 更新导出模板
     */
    @PutMapping("/templates/{id}")
    public ResponseEntity<ExportTemplate> updateTemplate(@PathVariable Long id, 
                                                        @RequestBody ExportTemplate template) {
        ExportTemplate updated = templateExportService.updateTemplate(id, template);
        if (updated != null) {
            return ResponseEntity.ok(updated);
        }
        return ResponseEntity.notFound().build();
    }
    
    /**
     * 删除导出模板
     */
    @DeleteMapping("/templates/{id}")
    public ResponseEntity<Void> deleteTemplate(@PathVariable Long id) {
        templateExportService.deleteTemplate(id);
        return ResponseEntity.ok().build();
    }
    
    /**
     * 根据模板代码获取模板信息
     */
    @GetMapping("/templates/code/{templateCode}")
    public ResponseEntity<ExportTemplate> getTemplateByCode(@PathVariable String templateCode) {
        List<ExportTemplate> templates = templateExportService.getAllActiveTemplates();
        return templates.stream()
                .filter(t -> t.getTemplateCode().equals(templateCode))
                .findFirst()
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    /**
     * 初始化示例模板
     */
    @PostMapping("/init-templates")
    public ResponseEntity<Map<String, Object>> initSampleTemplates() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // 用户基本信息模板
            ExportTemplate userBasicTemplate = new ExportTemplate();
            userBasicTemplate.setTemplateName("用户基本信息");
            userBasicTemplate.setTemplateCode("USER_BASIC");
            userBasicTemplate.setEntityClass("com.example.excel_export.entity.User");
            userBasicTemplate.setFields(List.of("id", "username", "email", "phone", "department"));
            userBasicTemplate.setDescription("用户基本信息导出模板，包含ID、用户名、邮箱、电话和部门");
            templateExportService.createTemplate(userBasicTemplate);
            
            // 用户薪资信息模板
            ExportTemplate userSalaryTemplate = new ExportTemplate();
            userSalaryTemplate.setTemplateName("用户薪资信息");
            userSalaryTemplate.setTemplateCode("USER_SALARY");
            userSalaryTemplate.setEntityClass("com.example.excel_export.entity.User");
            userSalaryTemplate.setFields(List.of("id", "username", "department", "salary"));
            userSalaryTemplate.setDescription("用户薪资信息导出模板，包含ID、用户名、部门和薪资");
            templateExportService.createTemplate(userSalaryTemplate);
            
            // 用户完整信息模板
            ExportTemplate userFullTemplate = new ExportTemplate();
            userFullTemplate.setTemplateName("用户完整信息");
            userFullTemplate.setTemplateCode("USER_FULL");
            userFullTemplate.setEntityClass("com.example.excel_export.entity.User");
            userFullTemplate.setFields(List.of("id", "username", "email", "phone", "age", "address", "department", "salary", "createTime", "updateTime"));
            userFullTemplate.setDescription("用户完整信息导出模板，包含所有用户信息字段");
            templateExportService.createTemplate(userFullTemplate);
            
            response.put("message", "示例模板初始化成功");
            response.put("templates", 3);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("message", "模板初始化失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}