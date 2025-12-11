package com.example.excel_export.service;

import com.example.excel_export.entity.ExportConfig;
import com.example.excel_export.entity.ExportTemplate;
import com.example.excel_export.repository.ExportTemplateRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class TemplateExportService {
    
    @Autowired
    private ExcelExportService excelExportService;
    
    @Autowired
    private ExportTemplateRepository templateRepository;
    
    @Autowired
    private ApplicationContext applicationContext;
    
    private final Map<String, ExportDataService<?>> dataServiceMap = new HashMap<>();
    
    /**
     * 根据模板代码导出数据
     * @param templateCode 模板代码
     * @param conditions 查询条件
     * @param response HTTP响应
     */
    public void exportByTemplate(String templateCode, Map<String, Object> conditions, HttpServletResponse response) throws IOException {
        // 获取导出模板
        ExportTemplate template = templateRepository.findByTemplateCodeAndIsActive(templateCode, true)
                .orElseThrow(() -> new IllegalArgumentException("模板不存在或已禁用: " + templateCode));
        if (template == null) {
            throw new IllegalArgumentException("模板不存在或已禁用: " + templateCode);
        }
        
        // 获取数据服务
        ExportDataService<?> dataService = getDataService(template.getEntityClass());
        if (dataService == null) {
            throw new IllegalArgumentException("未找到对应的数据服务: " + template.getEntityClass());
        }
        
        // 查询数据
        List<?> dataList = dataService.findByConditions(conditions);
        
        // 转换为ExportConfig进行导出
        ExportConfig config = convertToExportConfig(template);
        
        // 执行导出
        excelExportService.exportToExcel(dataList, config, response);
    }
    
    /**
     * 获取所有可用的导出模板
     */
    public List<ExportTemplate> getAllActiveTemplates() {
        return templateRepository.findByIsActive(true);
    }
    
    /**
     * 创建新的导出模板
     */
    public ExportTemplate createTemplate(ExportTemplate template) {
        template.setUpdateTime(java.time.LocalDateTime.now());
        return templateRepository.save(template);
    }
    
    /**
     * 更新导出模板
     */
    public ExportTemplate updateTemplate(Long id, ExportTemplate template) {
        ExportTemplate existing = templateRepository.findById(id).orElse(null);
        if (existing != null) {
            existing.setTemplateName(template.getTemplateName());
            existing.setTemplateCode(template.getTemplateCode());
            existing.setEntityClass(template.getEntityClass());
            existing.setFields(template.getFields());
            existing.setDescription(template.getDescription());
            existing.setIsActive(template.getIsActive());
            existing.setUpdateTime(java.time.LocalDateTime.now());
            return templateRepository.save(existing);
        }
        return null;
    }
    
    /**
     * 删除模板（逻辑删除）
     */
    public void deleteTemplate(Long id) {
        ExportTemplate template = templateRepository.findById(id).orElse(null);
        if (template != null) {
            template.setIsActive(false);
            template.setUpdateTime(java.time.LocalDateTime.now());
            templateRepository.save(template);
        }
    }
    
    /**
     * 根据实体类获取数据服务
     */
    private ExportDataService<?> getDataService(String entityClassName) {
        if (dataServiceMap.containsKey(entityClassName)) {
            return dataServiceMap.get(entityClassName);
        }
        
        try {
            // 根据实体类名推断服务bean名称
            String simpleClassName = entityClassName.substring(entityClassName.lastIndexOf('.') + 1);
            String beanName = Character.toLowerCase(simpleClassName.charAt(0)) + simpleClassName.substring(1) + "ExportDataService";
            
            ExportDataService<?> dataService = (ExportDataService<?>) applicationContext.getBean(beanName);
            dataServiceMap.put(entityClassName, dataService);
            return dataService;
        } catch (Exception e) {
            return null;
        }
    }
    
    /**
     * 将ExportTemplate转换为ExportConfig
     */
    private ExportConfig convertToExportConfig(ExportTemplate template) {
        ExportConfig config = new ExportConfig();
        config.setEntityName(template.getTemplateName());
        config.setTableName(template.getTemplateCode());
        config.setFields(template.getFields());
        config.setDescription(template.getDescription());
        return config;
    }
}