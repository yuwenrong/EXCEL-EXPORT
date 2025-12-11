package com.example.excel_export.service;

import java.util.List;
import java.util.Map;

public interface ExportDataService<T> {
    
    /**
     * 根据条件查询数据
     * @param conditions 查询条件
     * @return 数据列表
     */
    List<T> findByConditions(Map<String, Object> conditions);
    
    /**
     * 获取所有数据
     * @return 数据列表
     */
    List<T> findAll();
    
    /**
     * 获取实体类型
     * @return 实体Class
     */
    Class<T> getEntityClass();
}