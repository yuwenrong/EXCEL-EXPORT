package com.example.excel_export.service;

import com.example.excel_export.dto.DynamicExportRequest;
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

/**
 * 通用导出服务
 * 支持任意实体的动态字段导出
 */
@Service
public class DynamicExportService {
    
    @Autowired
    private ExcelExportService excelExportService;
    
    @Autowired
    private ApplicationContext applicationContext;
    
    @Autowired
    private ExportTemplateRepository templateRepository;
    
    /**
     * 缓存已找到的数据服务
     */
    private final Map<String, ExportDataService<?>> dataServiceCache = new HashMap<>();
    
    /**
     * 通用导出方法
     * 支持基于模板的字段过滤导出
     * @param request 导出请求
     * @param response HTTP响应
     */
    public void dynamicExport(DynamicExportRequest request, HttpServletResponse response) throws IOException {
        ExportConfig config;
        ExportDataService<?> dataService;
        
        if (request.getTemplateCode() != null && !request.getTemplateCode().trim().isEmpty()) {
            // 基于模板的导出
            ExportTemplate template = templateRepository.findByTemplateCodeAndIsActive(request.getTemplateCode(), true)
                    .orElseThrow(() -> new IllegalArgumentException("模板不存在或已禁用: " + request.getTemplateCode()));
            
            // 获取数据服务
            dataService = getDataService(template.getEntityClass());
            if (dataService == null) {
                throw new IllegalArgumentException("未找到对应的数据服务: " + template.getEntityClass());
            }
            
            // 创建基于模板的导出配置，支持字段过滤
            config = createTemplateBasedConfig(template, request.getFields());
        } else {
            // 基于实体类的导出
            if (request.getEntityClass() == null || request.getEntityClass().trim().isEmpty()) {
                throw new IllegalArgumentException("模板代码或实体类名必须提供其中一个");
            }
            
            // 获取数据服务
            dataService = getDataService(request.getEntityClass());
            if (dataService == null) {
                throw new IllegalArgumentException("未找到对应的数据服务: " + request.getEntityClass());
            }
            
            // 创建基于实体类的导出配置
            config = createEntityBasedConfig(request);
        }
        
        // 查询数据
        List<?> dataList = dataService.findByConditions(request.getConditions());
        
        // 设置响应头
        String fileName = request.getFileName() != null ? request.getFileName() : 
                         config.getEntityName() + "_" + System.currentTimeMillis();
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=\"" + fileName + ".xlsx\"");
        
        // 执行导出
        excelExportService.exportToExcel(dataList, config, response);
    }
    
    /**
     * 获取实体类的可用字段列表
     * @param entityClass 实体类全限定名
     * @return 字段列表
     */
    public List<String> getAvailableFields(String entityClass) {
        ExportDataService<?> dataService = getDataService(entityClass);
        if (dataService == null) {
            throw new IllegalArgumentException("未找到对应的数据服务: " + entityClass);
        }
        
        // 通过反射获取实体类的所有字段
        Class<?> clazz = dataService.getEntityClass();
        return java.util.Arrays.stream(clazz.getDeclaredFields())
                .map(java.lang.reflect.Field::getName)
                .filter(field -> !field.equals("serialVersionUID"))
                .sorted()
                .collect(java.util.stream.Collectors.toList());
    }
    
    /**
     * 获取所有支持的实体类型
     * @return 实体类型列表
     */
    public Map<String, String> getSupportedEntities() {
        Map<String, String> entities = new HashMap<>();
        
        // 获取所有实现ExportDataService接口的Bean
        Map<String, ?> dataServiceBeans = 
            applicationContext.getBeansOfType(ExportDataService.class);
        
        for (Map.Entry<String, ?> entry : dataServiceBeans.entrySet()) {
            ExportDataService<?> dataService = (ExportDataService<?>) entry.getValue();
            Class<?> entityClass = dataService.getEntityClass();
            String className = entityClass.getName();
            String simpleName = entityClass.getSimpleName();
            entities.put(className, simpleName);
        }
        
        return entities;
    }
    
    /**
     * 获取指定模板的字段列表
     * @param templateCode 模板代码
     * @return 模板字段列表
     */
    public List<String> getTemplateFields(String templateCode) {
        ExportTemplate template = templateRepository.findByTemplateCodeAndIsActive(templateCode, true)
                .orElseThrow(() -> new IllegalArgumentException("模板不存在或已禁用: " + templateCode));
        return template.getFields();
    }
    
    /**
     * 获取所有可用模板的简要信息
     * @return 模板信息列表
     */
    public java.util.List<Map<String, Object>> getAvailableTemplates() {
        java.util.List<ExportTemplate> templates = templateRepository.findByIsActive(true);
        return templates.stream()
                .map(template -> {
                    Map<String, Object> info = new HashMap<>();
                    info.put("templateCode", template.getTemplateCode());
                    info.put("templateName", template.getTemplateName());
                    info.put("entityClass", template.getEntityClass());
                    info.put("fields", template.getFields());
                    info.put("description", template.getDescription());
                    return info;
                })
                .collect(java.util.stream.Collectors.toList());
    }
    
    /**
     * 根据实体类名获取数据服务
     * @param entityClassName 实体类全限定名
     * @return 数据服务实例
     */
    private ExportDataService<?> getDataService(String entityClassName) {
        // 先从缓存中查找
        if (dataServiceCache.containsKey(entityClassName)) {
            return dataServiceCache.get(entityClassName);
        }
        
        try {
            // 根据实体类名推断服务bean名称
            String simpleClassName = entityClassName.substring(entityClassName.lastIndexOf('.') + 1);
            String beanName = Character.toLowerCase(simpleClassName.charAt(0)) + simpleClassName.substring(1) + "ExportDataService";
            
            ExportDataService<?> dataService = (ExportDataService<?>) applicationContext.getBean(beanName);
            
            // 验证实体类是否匹配
            if (dataService.getEntityClass().getName().equals(entityClassName)) {
                dataServiceCache.put(entityClassName, dataService);
                return dataService;
            }
            
        } catch (Exception e) {
            // 尝试通过类型匹配查找
            Map<String, ?> dataServiceBeans = 
                applicationContext.getBeansOfType(ExportDataService.class);
            
            for (Object serviceObj : dataServiceBeans.values()) {
                ExportDataService<?> service = (ExportDataService<?>) serviceObj;
                if (service.getEntityClass().getName().equals(entityClassName)) {
                    dataServiceCache.put(entityClassName, service);
                    return service;
                }
            }
        }
        
        return null;
    }
    
    /**
     * 基于模板创建导出配置，支持字段过滤
     * @param template 导出模板
     * @param requestedFields 请求的字段列表（可作为过滤器）
     * @return 导出配置
     */
    private ExportConfig createTemplateBasedConfig(ExportTemplate template, List<String> requestedFields) {
        ExportConfig config = new ExportConfig();
        config.setEntityName(template.getTemplateName());
        config.setTableName(template.getTemplateCode());
        
        // 字段过滤逻辑
        List<String> templateFields = template.getFields();
        if (requestedFields != null && !requestedFields.isEmpty()) {
            // 只导出模板中存在的且在请求字段中的字段
            List<String> filteredFields = templateFields.stream()
                    .filter(requestedFields::contains)
                    .collect(java.util.stream.Collectors.toList());
            
            if (filteredFields.isEmpty()) {
                throw new IllegalArgumentException("请求的字段在模板中都不存在。模板字段: " + templateFields + 
                                                  ", 请求字段: " + requestedFields);
            }
            
            config.setFields(filteredFields);
            config.setDescription(template.getDescription() + " (已过滤字段: " + filteredFields + ")");
        } else {
            // 导出模板中的所有字段
            config.setFields(templateFields);
            config.setDescription(template.getDescription());
        }
        
        return config;
    }
    
    /**
     * 基于实体类创建导出配置
     * @param request 导出请求
     * @return 导出配置
     */
    private ExportConfig createEntityBasedConfig(DynamicExportRequest request) {
        ExportConfig config = new ExportConfig();
        
        // 获取实体类简单名作为配置名称
        String simpleClassName = request.getEntityClass()
                .substring(request.getEntityClass().lastIndexOf('.') + 1);
        config.setEntityName(simpleClassName);
        config.setTableName(simpleClassName.toLowerCase());
        
        // 设置字段
        if (request.getFields() != null && !request.getFields().isEmpty()) {
            config.setFields(request.getFields());
        } else {
            // 如果没有指定字段，获取所有可用字段
            config.setFields(getAvailableFields(request.getEntityClass()));
        }
        
        // 设置描述
        config.setDescription(request.getDescription() != null ? 
                request.getDescription() : "通用导出 - " + simpleClassName);
        
        return config;
    }
}