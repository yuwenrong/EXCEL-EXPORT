package com.example.excel_export.service;

import com.example.excel_export.entity.ImportTemplate;
import com.example.excel_export.validator.DataValidator;

import java.util.List;
import java.util.Map;

/**
 * 导入数据处理器接口
 * 负责处理特定实体的数据导入逻辑
 */
public interface ImportDataProcessor<T> {
    
    /**
     * 获取支持的实体类型
     * @return 实体Class
     */
    Class<T> getSupportedEntityClass();
    
    /**
     * 获取数据校验器
     * @return 数据校验器
     */
    DataValidator<T> getDataValidator();
    
    /**
     * 批量保存实体数据
     * @param entities 实体列表
     * @return 保存成功的数量
     */
    int batchSave(List<T> entities);
    
    /**
     * 批量保存实体数据（支持Object类型列表）
     * @param entities 实体列表（可能是Object类型）
     * @return 保存成功的数量
     */
    @SuppressWarnings("unchecked")
    default int batchSaveObjects(List<Object> entities) {
        return batchSave((List<T>) (List<?>) entities);
    }
    
    /**
     * 将Map数据转换为实体对象
     * @param rowData Map格式的数据
     * @param template 导入模板
     * @return 转换后的实体对象
     */
    T convertToEntity(Map<String, Object> rowData, ImportTemplate template);
    
    /**
     * 获取批量处理大小
     * @return 批量大小
     */
    default int getBatchSize() {
        return 200; // 默认每批200条
    }
    
    /**
     * 处理前置操作
     * @param template 导入模板
     */
    default void beforeProcess(ImportTemplate template) {
        // 子类可重写此方法进行前置处理
    }
    
    /**
     * 处理后置操作
     * @param template 导入模板
     * @param successCount 成功数量
     * @param failCount 失败数量
     */
    default void afterProcess(ImportTemplate template, int successCount, int failCount) {
        // 子类可重写此方法进行后置处理
    }
}