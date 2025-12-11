package com.example.excel_export.controller;

import com.example.excel_export.entity.ExportConfig;
import com.example.excel_export.entity.User;
import com.example.excel_export.service.ExcelExportService;
import com.example.excel_export.service.ExportConfigService;
import com.example.excel_export.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/export")
@CrossOrigin(origins = "*")
public class ExportController {
    
    @Autowired
    private ExcelExportService excelExportService;
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private ExportConfigService exportConfigService;
    
    @GetMapping("/users")
    public void exportUsers(HttpServletResponse response,
                           @RequestParam(required = false) String fields,
                           @RequestParam(required = false) String username,
                           @RequestParam(required = false) String email,
                           @RequestParam(required = false) String department) throws IOException {
        
        // 获取用户数据
        List<User> users = userService.findUsersByConditions(username, email, department);
        
        // 创建导出配置
        ExportConfig config = createExportConfig(fields);
        
        // 导出Excel
        excelExportService.exportToExcel(users, config, response);
    }
    
    @PostMapping("/config")
    public ResponseEntity<ExportConfig> createExportConfig(@RequestBody ExportConfig config) {
        ExportConfig savedConfig = exportConfigService.saveConfig(config);
        return ResponseEntity.ok(savedConfig);
    }
    
    @GetMapping("/config")
    public ResponseEntity<List<ExportConfig>> getAllExportConfigs() {
        List<ExportConfig> configs = exportConfigService.getAllConfigs();
        return ResponseEntity.ok(configs);
    }
    
    @GetMapping("/config/{entityName}")
    public ResponseEntity<ExportConfig> getExportConfigByEntityName(@PathVariable String entityName) {
        ExportConfig config = exportConfigService.getConfigByEntityName(entityName);
        if (config != null) {
            return ResponseEntity.ok(config);
        }
        return ResponseEntity.notFound().build();
    }
    
    @PostMapping("/users/by-config")
    public void exportUsersByConfig(@RequestBody Map<String, Object> request, 
                                   HttpServletResponse response) throws IOException {
        String entityName = (String) request.get("entityName");
        Map<String, String> conditions = (Map<String, String>) request.get("conditions");
        
        // 获取导出配置
        ExportConfig config = exportConfigService.getConfigByEntityName(entityName);
        if (config == null) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            response.getWriter().write("Export configuration not found for entity: " + entityName);
            return;
        }
        
        // 获取用户数据
        String username = conditions != null ? conditions.get("username") : null;
        String email = conditions != null ? conditions.get("email") : null;
        String department = conditions != null ? conditions.get("department") : null;
        List<User> users = userService.findUsersByConditions(username, email, department);
        
        // 导出Excel
        excelExportService.exportToExcel(users, config, response);
    }
    
    @GetMapping("/sample-data")
    public ResponseEntity<Map<String, Object>> getSampleData() {
        Map<String, Object> response = new HashMap<>();
        
        // 创建示例用户数据
        List<User> sampleUsers = Arrays.asList(
            new User("张三", "zhangsan@example.com", "13800138001", 25, "北京市朝阳区", "技术部", 8000.0),
            new User("李四", "lisi@example.com", "13800138002", 30, "北京市海淀区", "市场部", 9000.0),
            new User("王五", "wangwu@example.com", "13800138003", 28, "北京市西城区", "人事部", 7000.0)
        );
        
        // 保存示例数据
        for (User user : sampleUsers) {
            userService.saveUser(user);
        }
        
        // 创建示例导出配置
        ExportConfig userConfig = new ExportConfig();
        userConfig.setEntityName("User");
        userConfig.setTableName("users");
        userConfig.setFields(Arrays.asList("id", "username", "email", "phone", "age", "department", "salary"));
        userConfig.setDescription("用户信息导出配置");
        exportConfigService.saveConfig(userConfig);
        
        response.put("message", "Sample data created successfully");
        response.put("users", sampleUsers.size());
        response.put("configs", 1);
        
        return ResponseEntity.ok(response);
    }
    
    private ExportConfig createExportConfig(String fields) {
        ExportConfig config = new ExportConfig();
        config.setEntityName("User");
        config.setTableName("users");
        
        if (fields != null && !fields.trim().isEmpty()) {
            config.setFields(Arrays.asList(fields.split(",")));
        } else {
            // 默认导出字段
            config.setFields(Arrays.asList("id", "username", "email", "phone", "age", "department", "salary"));
        }
        
        config.setDescription("用户信息导出");
        return config;
    }
}