package com.example.excel_export.service;

import com.example.excel_export.dto.ImportRequest;
import com.example.excel_export.dto.ImportResult;
import com.example.excel_export.entity.ImportLog;
import com.example.excel_export.entity.ImportTemplate;
import com.example.excel_export.repository.ImportLogRepository;
import com.example.excel_export.repository.ImportTemplateRepository;
import com.example.excel_export.validator.DataValidator;
import com.example.excel_export.dto.ImportResult.FailedRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.concurrent.CompletableFuture;

/**
 * 通用导入服务
 * 支持同步和异步导入，包含数据校验和异常处理
 */
@Service
public class DynamicImportService {
    
    @Autowired
    private ImportTemplateRepository templateRepository;
    
    @Autowired
    private ImportLogRepository logRepository;
    
    @Autowired
    private ApplicationContext applicationContext;
    
    @Autowired
    private ExcelReaderService excelReaderService;
    
    // 文件存储目录
    private static final String UPLOAD_DIR = "uploads";
    private static final String ERROR_DIR = "errors";
    
    /**
     * 导入Excel文件
     * @param file 上传的文件
     * @param request 导入请求
     * @return 导入结果
     */
    @Transactional
    public ImportResult importExcel(MultipartFile file, ImportRequest request) {
        try {
            // 1. 获取导入模板
            ImportTemplate template = templateRepository.findByTemplateCodeAndIsActive(request.getTemplateCode(), true)
                    .orElseThrow(() -> new IllegalArgumentException("模板不存在或已禁用: " + request.getTemplateCode()));
            
            // 2. 创建导入日志
            ImportLog importLog = createImportLog(template, file, request);
            importLog = logRepository.save(importLog);
            
            // 3. 保存上传文件
            String filePath = saveUploadFile(file);
            importLog.setFilePath(filePath);
            
            // 4. 根据导入方式处理
            if ("ASYNC".equalsIgnoreCase(request.getImportMode())) {
                // 异步处理
                return processAsyncImport(importLog, template, filePath, request).get();
            } else {
                // 同步处理
                return processSyncImport(importLog, template, filePath, request);
            }
            
        } catch (Exception e) {
            throw new RuntimeException("导入失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 同步导入处理
     */
    private ImportResult processSyncImport(ImportLog importLog, ImportTemplate template, 
                                     String filePath, ImportRequest request) {
        try {
            // 读取Excel数据
            List<Map<String, Object>> excelData = readExcelFile(filePath, template);
            importLog.setTotalRecords(excelData.size());
            
            // 处理数据导入
            ImportResult result = processImportData(importLog, template, excelData, request);
            
            // 更新日志状态
            updateLogStatus(importLog, result);
            
            return result;
            
        } catch (Exception e) {
            String errorMsg = "同步导入处理失败: " + e.getMessage();
            importLog.complete("FAILED", errorMsg);
            logRepository.save(importLog);
            
            ImportResult result = new ImportResult();
            result.setLogId(importLog.getId());
            result.setStatus("FAILED");
            result.setErrorMessage(errorMsg);
            return result;
        }
    }
    
    /**
     * 异步导入处理
     */
    @Async
    public CompletableFuture<ImportResult> processAsyncImport(ImportLog importLog, ImportTemplate template, 
                                                        String filePath, ImportRequest request) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                // 读取Excel数据
                List<Map<String, Object>> excelData = readExcelFile(filePath, template);
                importLog.setTotalRecords(excelData.size());
                
                // 处理数据导入
                ImportResult result = processImportData(importLog, template, excelData, request);
                
                // 更新日志状态
                updateLogStatus(importLog, result);
                
                return result;
                
            } catch (Exception e) {
                String errorMsg = "异步导入处理失败: " + e.getMessage();
                importLog.complete("FAILED", errorMsg);
                logRepository.save(importLog);
                
                ImportResult result = new ImportResult();
                result.setLogId(importLog.getId());
                result.setStatus("FAILED");
                result.setErrorMessage(errorMsg);
                return result;
            }
        });
    }
    
    /**
     * 处理导入数据
     */
    private ImportResult processImportData(ImportLog importLog, ImportTemplate template, 
                                       List<Map<String, Object>> excelData, ImportRequest request) {
        
        List<FailedRecord> failedRecords = new ArrayList<>();
        int successCount = 0;
        int failCount = 0;
        
        // 获取数据处理器
        ImportDataProcessor<?> dataProcessor = getDataProcessor(template.getEntityClass());
        if (dataProcessor == null) {
            throw new IllegalArgumentException("未找到对应的数据处理器: " + template.getEntityClass());
        }
        
        // 执行前置处理
        dataProcessor.beforeProcess(template);
        
        // 批量处理数据
        int batchSize = request.getBatchSize() != null ? request.getBatchSize() : dataProcessor.getBatchSize();
        List<Object> batchEntities = new ArrayList<>();
        
        for (int i = 0; i < excelData.size(); i++) {
            Map<String, Object> rowData = excelData.get(i);
            
            try {
                // 数据转换
                Object entity = dataProcessor.convertToEntity(rowData, template);
                
                // 数据校验
                DataValidator.ValidationResult validation = validateData(dataProcessor.getDataValidator(), entity, rowData, template);
                
                if (!validation.isValid()) {
                    failCount++;
                    failedRecords.add(new FailedRecord(i + 1, rowData.toString(), validation.getErrorMessage(), validation.getErrorCode()));
                    importLog.incrementFailed();
                    
                    if (!request.getSkipErrors()) {
                        break; // 如果不跳过错误，则停止处理
                    }
                    continue;
                }
                
                // 添加到批次
                batchEntities.add(entity);
                
                // 批量保存
                if (batchEntities.size() >= batchSize) {
                    successCount += dataProcessor.batchSaveObjects(batchEntities);
                    batchEntities.clear();
                    importLog.setSuccessRecords(successCount);
                    logRepository.save(importLog); // 定期保存进度
                }
                
            } catch (Exception e) {
                failCount++;
                failedRecords.add(new FailedRecord(i + 1, rowData.toString(), e.getMessage(), "PROCESS_ERROR"));
                importLog.incrementFailed();
                
                if (!request.getSkipErrors()) {
                    break;
                }
            }
        }
        
        // 处理剩余的批次数据
        if (!batchEntities.isEmpty()) {
            successCount += dataProcessor.batchSaveObjects(batchEntities);
        }
        
        // 生成错误文件（如果有错误记录）
        String errorFilePath = null;
        if (!failedRecords.isEmpty()) {
            errorFilePath = generateErrorFile(failedRecords, template.getTemplateCode());
            importLog.setErrorFilePath(errorFilePath);
        }
        
        // 执行后置处理
        dataProcessor.afterProcess(template, successCount, failCount);
        
        // 更新最终状态
        String status = failCount == 0 ? "SUCCESS" : 
                      (successCount == 0 ? "FAILED" : "PARTIAL_SUCCESS");
        
        importLog.complete(status, null);
        logRepository.save(importLog);
        
        // 构建返回结果
        ImportResult result = new ImportResult(importLog.getId(), status, 
                excelData.size(), successCount, failCount);
        result.setFailedRecordsDetail(failedRecords);
        result.setErrorFileUrl(errorFilePath != null ? "/api/import/error-file/" + Paths.get(errorFilePath).getFileName().toString() : null);
        result.setDurationMs(importLog.getDurationMs());
        
        return result;
    }
    
    /**
     * 读取Excel文件
     */
    private List<Map<String, Object>> readExcelFile(String filePath, ImportTemplate template) {
        try (InputStream inputStream = Files.newInputStream(Paths.get(filePath))) {
            // 使用EasyExcel读取Excel文件
            return excelReaderService.readExcel(inputStream, template);
        } catch (IOException e) {
            throw new RuntimeException("读取Excel文件失败: " + e.getMessage(), e);
        }
    }
    

    
    /**
     * 校验数据
     */
    @SuppressWarnings("unchecked")
    private DataValidator.ValidationResult validateData(DataValidator<?> validator, Object entity, Map<String, Object> rowData, ImportTemplate template) {
        try {
            Class<?> entityClass = validator.getSupportedEntityClass();
            Method validateMethod = validator.getClass().getMethod("validate", entityClass, Map.class, ImportTemplate.class);
            return (com.example.excel_export.validator.DataValidator.ValidationResult) validateMethod.invoke(validator, entity, rowData, template);
        } catch (Exception e) {
            return DataValidator.ValidationResult.error("数据校验失败: " + e.getMessage());
        }
    }
    

    
    /**
     * 生成错误文件
     */
    private String generateErrorFile(List<FailedRecord> failedRecords, String templateCode) {
        try {
            // 确保错误文件目录存在
            Path errorDir = Paths.get(ERROR_DIR);
            if (!Files.exists(errorDir)) {
                Files.createDirectories(errorDir);
            }
            
            // 生成错误文件
            String fileName = templateCode + "_errors_" + System.currentTimeMillis() + ".csv";
            Path errorFile = errorDir.resolve(fileName);
            
            try (BufferedWriter writer = Files.newBufferedWriter(errorFile)) {
                // 写入CSV头部
                writer.write("行号,数据,错误信息,错误代码");
                writer.newLine();
                
                // 写入错误记录
                for (FailedRecord record : failedRecords) {
                    writer.write(String.format("%d,\"%s\",\"%s\",\"%s\"", 
                            record.getRowNumber(), record.getData(), record.getErrorMessage(), record.getErrorCode()));
                    writer.newLine();
                }
            }
            
            return errorFile.toString();
            
        } catch (IOException e) {
            throw new RuntimeException("生成错误文件失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 保存上传文件
     */
    private String saveUploadFile(MultipartFile file) throws IOException {
        // 确保上传目录存在
        Path uploadDir = Paths.get(UPLOAD_DIR);
        if (!Files.exists(uploadDir)) {
            Files.createDirectories(uploadDir);
        }
        
        // 生成唯一文件名
        String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
        Path filePath = uploadDir.resolve(fileName);
        
        // 保存文件
        Files.copy(file.getInputStream(), filePath);
        
        return filePath.toString();
    }
    

    
    /**
     * 创建导入日志
     */
    private ImportLog createImportLog(ImportTemplate template, MultipartFile file, ImportRequest request) {
        return new ImportLog(
                template.getTemplateCode(),
                template.getTemplateName(),
                file.getOriginalFilename(),
                null, // 文件路径稍后设置
                file.getSize(),
                request.getImportMode(),
                request.getCreatedBy()
        );
    }
    
    /**
     * 更新日志状态
     */
    private void updateLogStatus(ImportLog importLog, ImportResult result) {
        importLog.complete(result.getStatus(), result.getErrorMessage());
        logRepository.save(importLog);
    }
    
    /**
     * 获取数据处理器
     */
    @SuppressWarnings("unchecked")
    private ImportDataProcessor<?> getDataProcessor(String entityClassName) {
        try {
            String simpleClassName = entityClassName.substring(entityClassName.lastIndexOf('.') + 1);
            String beanName = Character.toLowerCase(simpleClassName.charAt(0)) + simpleClassName.substring(1) + "ImportProcessor";
            
            return (ImportDataProcessor<?>) applicationContext.getBean(beanName);
            
        } catch (Exception e) {
            return null;
        }
    }
    

    
    /**
     * 获取导入日志详情
     */
    public ImportLog getImportLog(Long logId) {
        return logRepository.findById(logId).orElse(null);
    }
    
    /**
     * 获取导入日志列表
     */
    public List<ImportLog> getImportLogs(String templateCode, String createdBy) {
        if (templateCode != null && createdBy != null) {
            // 根据模板代码和创建者查询
            return logRepository.findByTemplateCodeOrderByCreateTimeDesc(templateCode).stream()
                    .filter(log -> createdBy.equals(log.getCreatedBy()))
                    .toList();
        } else if (templateCode != null) {
            return logRepository.findByTemplateCodeOrderByCreateTimeDesc(templateCode);
        } else if (createdBy != null) {
            return logRepository.findByCreatedByOrderByCreateTimeDesc(createdBy);
        } else {
            return logRepository.findAll();
        }
    }
}