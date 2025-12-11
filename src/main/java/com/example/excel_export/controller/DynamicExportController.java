package com.example.excel_export.controller;

import com.example.excel_export.dto.DynamicExportRequest;
import com.example.excel_export.service.DynamicExportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 通用导出控制器
 * 支持任意实体的动态字段导出
 */
@RestController
@RequestMapping("/api/export/dynamic")
@CrossOrigin(origins = "*")
public class DynamicExportController {
    
    @Autowired
    private DynamicExportService dynamicExportService;
    
    /**
     * 通用导出接口
     * 支持POST方式，适用于复杂参数
     */
    @PostMapping("/export")
    public void exportByRequest(@RequestBody DynamicExportRequest request, 
                               HttpServletResponse response) throws IOException {
        dynamicExportService.dynamicExport(request, response);
    }
    
    /**
     * 通用导出接口
     * 支持GET方式，适用于简单参数
     */
    @GetMapping("/export")
    public void exportByParams(@RequestParam(required = false) String templateCode,
                             @RequestParam(required = false) String entityClass,
                             @RequestParam(required = false) String fields,
                             @RequestParam(required = false) String conditions,
                             @RequestParam(required = false) String fileName,
                             @RequestParam(required = false) String description,
                             HttpServletResponse response) throws IOException {
        
        // 验证参数
        if ((templateCode == null || templateCode.trim().isEmpty()) && 
            (entityClass == null || entityClass.trim().isEmpty())) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write("模板代码或实体类名必须提供其中一个");
            return;
        }
        
        DynamicExportRequest request = new DynamicExportRequest();
        request.setTemplateCode(templateCode);
        request.setEntityClass(entityClass);
        
        // 解析字段参数
        if (fields != null && !fields.trim().isEmpty()) {
            request.setFields(List.of(fields.split(",")));
        }
        
        // 解析条件参数
        if (conditions != null && !conditions.trim().isEmpty()) {
            Map<String, Object> conditionMap = parseConditions(conditions);
            request.setConditions(conditionMap);
        }
        
        request.setFileName(fileName);
        request.setDescription(description);
        
        dynamicExportService.dynamicExport(request, response);
    }
    
    /**
     * 获取指定实体类的可用字段列表
     */
    @GetMapping("/fields/{entityClass}")
    public ResponseEntity<List<String>> getAvailableFields(@PathVariable String entityClass) {
        try {
            List<String> fields = dynamicExportService.getAvailableFields(entityClass);
            return ResponseEntity.ok(fields);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    /**
     * 获取所有支持的实体类型
     */
    @GetMapping("/entities")
    public ResponseEntity<Map<String, String>> getSupportedEntities() {
        Map<String, String> entities = dynamicExportService.getSupportedEntities();
        return ResponseEntity.ok(entities);
    }
    
    /**
     * 获取指定模板的字段列表
     */
    @GetMapping("/template-fields/{templateCode}")
    public ResponseEntity<List<String>> getTemplateFields(@PathVariable String templateCode) {
        try {
            List<String> fields = dynamicExportService.getTemplateFields(templateCode);
            return ResponseEntity.ok(fields);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    /**
     * 获取所有可用模板的简要信息
     */
    @GetMapping("/templates")
    public ResponseEntity<List<Map<String, Object>>> getAvailableTemplates() {
        try {
            List<Map<String, Object>> templates = dynamicExportService.getAvailableTemplates();
            return ResponseEntity.ok(templates);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    /**
     * 获取导出API使用示例
     */
    @GetMapping("/examples")
    public ResponseEntity<Map<String, Object>> getExportExamples() {
        Map<String, Object> examples = new HashMap<>();
        
        // POST示例
        Map<String, Object> postExample = new HashMap<>();
        postExample.put("url", "POST /api/export/dynamic/export");
        postExample.put("description", "通用导出接口，支持任意实体和字段组合");
        postExample.put("example", Map.of(
            "entityClass", "com.example.excel_export.entity.User",
            "fields", List.of("username", "age", "salary"),
            "conditions", Map.of("username", "张", "department", "技术部"),
            "fileName", "用户信息",
            "description", "用户基本信息导出"
        ));
        examples.put("POST示例", postExample);
        
        // GET示例
        Map<String, Object> getExample = new HashMap<>();
        getExample.put("url", "GET /api/export/dynamic/export");
        getExample.put("description", "通用导出接口，URL参数方式");
        getExample.put("parameters", Map.of(
            "entityClass", "com.example.excel_export.entity.User (必填)",
            "fields", "username,age,salary (可选，逗号分隔)",
            "conditions", "username:张,department:技术部 (可选，格式key:value)",
            "fileName", "用户信息 (可选)",
            "description", "导出描述 (可选)"
        ));
        getExample.put("example", "/api/export/dynamic/export?entityClass=com.example.excel_export.entity.User&fields=username,age,salary&conditions=username:张,department:技术部&fileName=用户信息");
        examples.put("GET示例", getExample);
        
        // 更多使用场景示例
        Map<String, Object> useCases = new HashMap<>();
        
        // 基于实体的导出
        useCases.put("场景1：基于实体-只导出用户名和年龄", Map.of(
            "method", "POST",
            "request", Map.of(
                "entityClass", "com.example.excel_export.entity.User",
                "fields", List.of("username", "age")
            )
        ));
        
        useCases.put("场景2：基于实体-导出所有字段", Map.of(
            "method", "POST", 
            "request", Map.of(
                "entityClass", "com.example.excel_export.entity.User"
            )
        ));
        
        useCases.put("场景3：基于实体-带条件的导出", Map.of(
            "method", "POST",
            "request", Map.of(
                "entityClass", "com.example.excel_export.entity.User",
                "fields", List.of("username", "department", "salary"),
                "conditions", Map.of("department", "技术部")
            )
        ));
        
        // 基于模板的导出（支持字段过滤）
        useCases.put("场景4：基于模板-导出所有模板字段", Map.of(
            "method", "POST",
            "request", Map.of(
                "templateCode", "USER_BASIC",
                "conditions", Map.of("department", "技术部")
            ),
            "note", "将导出USER_BASIC模板中的所有字段"
        ));
        
        useCases.put("场景5：基于模板-过滤导出部分字段", Map.of(
            "method", "POST",
            "request", Map.of(
                "templateCode", "USER_FULL",
                "fields", List.of("username", "age", "salary"),
                "conditions", Map.of("department", "技术部")
            ),
            "note", "只导出USER_FULL模板中存在且在fields参数中的字段"
        ));
        
        useCases.put("场景6：基于模板-只导出基本信息", Map.of(
            "method", "POST",
            "request", Map.of(
                "templateCode", "USER_FULL",
                "fields", List.of("username", "email")
            ),
            "note", "从完整的用户信息模板中只导出姓名和邮箱"
        ));
        
        examples.put("使用场景", useCases);
        
        return ResponseEntity.ok(examples);
    }
    
    /**
     * 解析条件参数字符串
     * 格式：key1:value1,key2:value2
     */
    private Map<String, Object> parseConditions(String conditionsStr) {
        Map<String, Object> conditionMap = new HashMap<>();
        
        if (conditionsStr == null || conditionsStr.trim().isEmpty()) {
            return conditionMap;
        }
        
        String[] pairs = conditionsStr.split(",");
        for (String pair : pairs) {
            String[] keyValue = pair.split(":");
            if (keyValue.length == 2) {
                String key = keyValue[0].trim();
                String value = keyValue[1].trim();
                conditionMap.put(key, value);
            }
        }
        
        return conditionMap;
    }
}