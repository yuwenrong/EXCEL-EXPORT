package com.example.excel_export.controller;

import com.example.excel_export.dto.ImportRequest;
import com.example.excel_export.dto.ImportResult;
import com.example.excel_export.entity.ImportLog;
import com.example.excel_export.entity.ImportTemplate;
import com.example.excel_export.repository.ImportTemplateRepository;
import com.example.excel_export.service.DynamicImportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 动态导入控制器
 * 提供基于模板的数据导入功能
 */
@RestController
@RequestMapping("/api/import/dynamic")
@CrossOrigin(origins = "*")
public class DynamicImportController {
    
    @Autowired
    private DynamicImportService importService;
    
    @Autowired
    private ImportTemplateRepository templateRepository;
    
    /**
     * 上传文件并导入数据
     */
    @PostMapping("/upload")
    public ResponseEntity<Map<String, Object>> uploadAndImport(
            @RequestParam("file") MultipartFile file,
            @RequestParam("templateCode") String templateCode,
            @RequestParam(defaultValue = "SYNC") String importMode,
            @RequestParam(defaultValue = "true") Boolean skipErrors,
            @RequestParam(defaultValue = "1000") Integer batchSize,
            @RequestParam(required = false) String createdBy) {
        
        try {
            // 验证文件
            if (file.isEmpty()) {
                return ResponseEntity.badRequest().body(createErrorResponse("文件不能为空"));
            }
            
            // 验证文件类型
            String contentType = file.getContentType();
            if (contentType == null || (!contentType.contains("spreadsheet") && !contentType.contains("excel"))) {
                return ResponseEntity.badRequest().body(createErrorResponse("请上传Excel文件"));
            }
            
            // 创建导入请求
            ImportRequest request = new ImportRequest(templateCode, importMode);
            request.setSkipErrors(skipErrors);
            request.setBatchSize(batchSize);
            request.setCreatedBy(createdBy);
            
            // 执行导入
            ImportResult result = importService.importExcel(file, request);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", result);
            
            if ("ASYNC".equals(importMode)) {
                response.put("message", "异步导入已启动，请通过日志ID查询导入状态");
            } else {
                response.put("message", "同步导入完成");
            }
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("导入失败: " + e.getMessage()));
        }
    }
    
    /**
     * 查询导入状态
     */
    @GetMapping("/status/{logId}")
    public ResponseEntity<Map<String, Object>> getImportStatus(@PathVariable Long logId) {
        try {
            ImportLog importLog = importService.getImportLog(logId);
            if (importLog == null) {
                return ResponseEntity.notFound().build();
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", importLog);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("查询失败: " + e.getMessage()));
        }
    }
    
    /**
     * 获取导入日志列表
     */
    @GetMapping("/logs")
    public ResponseEntity<Map<String, Object>> getImportLogs(
            @RequestParam(required = false) String templateCode,
            @RequestParam(required = false) String createdBy) {
        
        try {
            List<ImportLog> logs = importService.getImportLogs(templateCode, createdBy);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", logs);
            response.put("total", logs.size());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("查询失败: " + e.getMessage()));
        }
    }
    
    /**
     * 下载错误文件
     */
    @GetMapping("/error-file/{fileName}")
    public ResponseEntity<Resource> downloadErrorFile(@PathVariable String fileName) {
        try {
            Path filePath = Paths.get("errors").resolve(fileName);
            
            if (!Files.exists(filePath)) {
                return ResponseEntity.notFound().build();
            }
            
            Resource resource = new FileSystemResource(filePath);
            
            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .header(HttpHeaders.CONTENT_DISPOSITION, 
                            "attachment; filename=\"" + fileName + "\"")
                    .body(resource);
            
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * 获取所有可用模板
     */
    @GetMapping("/templates")
    public ResponseEntity<Map<String, Object>> getAvailableTemplates() {
        try {
            List<ImportTemplate> templates = templateRepository.findByIsActive(true);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", templates);
            response.put("total", templates.size());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("查询失败: " + e.getMessage()));
        }
    }
    
    /**
     * 获取导入模板详情
     */
    @GetMapping("/template/{templateCode}")
    public ResponseEntity<Map<String, Object>> getTemplateDetail(@PathVariable String templateCode) {
        try {
            ImportTemplate template = templateRepository.findByTemplateCodeAndIsActive(templateCode, true)
                    .orElse(null);
            
            if (template == null) {
                return ResponseEntity.notFound().build();
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", template);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("查询失败: " + e.getMessage()));
        }
    }
    
    /**
     * 获取导入API使用示例
     */
    @GetMapping("/examples")
    public ResponseEntity<Map<String, Object>> getImportExamples() {
        Map<String, Object> examples = new HashMap<>();
        
        // 文件上传示例
        Map<String, Object> uploadExample = new HashMap<>();
        uploadExample.put("url", "POST /api/import/dynamic/upload");
        uploadExample.put("method", "POST");
        uploadExample.put("contentType", "multipart/form-data");
        uploadExample.put("parameters", Map.of(
            "file", "Excel文件 (必填)",
            "templateCode", "模板代码 (必填)",
            "importMode", "导入方式：SYNC/ASYNC (可选，默认SYNC)",
            "skipErrors", "是否跳过错误：true/false (可选，默认true)",
            "batchSize", "批量大小：数字 (可选，默认1000)",
            "createdBy", "创建者：字符串 (可选)"
        ));
        examples.put("文件上传导入", uploadExample);
        
        // 使用示例
        Map<String, Object> usageExample = new HashMap<>();
        usageExample.put("同步导入", "POST /api/import/dynamic/upload?templateCode=USER_IMPORT&importMode=SYNC&skipErrors=true");
        usageExample.put("异步导入", "POST /api/import/dynamic/upload?templateCode=USER_IMPORT&importMode=ASYNC");
        usageExample.put("查询状态", "GET /api/import/dynamic/status/{logId}");
        usageExample.put("下载错误文件", "GET /api/import/dynamic/error-file/{fileName}");
        examples.put("使用示例", usageExample);
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", examples);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * 创建错误响应
     */
    private Map<String, Object> createErrorResponse(String message) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("message", message);
        response.put("timestamp", System.currentTimeMillis());
        return response;
    }
}