package com.example.excel_export.service;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.example.excel_export.entity.ImportTemplate;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Excel读取服务
 * 使用EasyExcel读取Excel文件并根据模板进行数据转换
 */
@Service
public class ExcelReaderService {
    
    /**
     * 读取Excel文件并根据模板转换为Map列表
     * @param inputStream Excel文件输入流
     * @param template 导入模板
     * @return 转换后的数据列表
     */
    public List<Map<String, Object>> readExcel(InputStream inputStream, ImportTemplate template) {
        MapDataListener listener = new MapDataListener(template);
        
        try {
            EasyExcel.read(inputStream, listener).sheet().doRead();
            return listener.getDataList();
        } catch (Exception e) {
            throw new RuntimeException("Excel文件读取失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * Map数据监听器
     * 负责读取Excel数据并根据模板进行字段映射
     */
    private static class MapDataListener extends AnalysisEventListener<Map<Integer, String>> {
        
        private final ImportTemplate template;
        private final List<Map<String, Object>> dataList = new ArrayList<>();
        private final List<String> headers = new ArrayList<>();
        
        public MapDataListener(ImportTemplate template) {
            this.template = template;
        }
        
        @Override
        public void invokeHeadMap(Map<Integer, String> headMap, AnalysisContext context) {
            // 读取表头
            headers.clear();
            for (Map.Entry<Integer, String> entry : headMap.entrySet()) {
                headers.add(entry.getValue());
            }
        }
        
        @Override
        public void invoke(Map<Integer, String> rowData, AnalysisContext context) {
            try {
                Map<String, Object> mappedData = new LinkedHashMap<>();
                Map<String, String> fieldMapping = template.getFieldMapping();
                
                // 根据字段映射转换数据
                if (fieldMapping != null && !fieldMapping.isEmpty()) {
                    for (Map.Entry<Integer, String> entry : rowData.entrySet()) {
                        int columnIndex = entry.getKey();
                        String excelColumn = getColumnName(columnIndex);
                        String cellValue = entry.getValue();
                        
                        // 查找对应的实体字段名
                        String entityField = fieldMapping.get(excelColumn);
                        if (entityField != null) {
                            mappedData.put(entityField, cellValue);
                        } else {
                            // 如果没有映射关系，直接使用列名
                            mappedData.put(excelColumn, cellValue);
                        }
                    }
                } else {
                    // 没有字段映射，直接使用原始数据
                    for (Map.Entry<Integer, String> entry : rowData.entrySet()) {
                        String columnName = getColumnName(entry.getKey());
                        mappedData.put(columnName, entry.getValue());
                    }
                }
                
                dataList.add(mappedData);
                
            } catch (Exception e) {
                // 记录错误但不中断处理
                System.err.println("处理行数据失败: " + e.getMessage());
            }
        }
        
        @Override
        public void doAfterAllAnalysed(AnalysisContext context) {
            // 读取完成后的处理
        }
        
        /**
         * 根据列索引获取列名
         */
        private String getColumnName(int columnIndex) {
            if (columnIndex < headers.size()) {
                return headers.get(columnIndex);
            }
            return "Column" + (columnIndex + 1);
        }
        
        public List<Map<String, Object>> getDataList() {
            return dataList;
        }
    }
    
    /**
     * 获取Excel文件的基本信息
     * @param inputStream Excel文件输入流
     * @return 文件信息
     */
    public ExcelFileInfo getExcelInfo(InputStream inputStream) {
        try {
            ExcelInfoListener listener = new ExcelInfoListener();
            EasyExcel.read(inputStream, listener).sheet().doRead();
            return listener.getFileInfo();
        } catch (Exception e) {
            throw new RuntimeException("获取Excel文件信息失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * Excel文件信息监听器
     */
    private static class ExcelInfoListener extends AnalysisEventListener<Map<Integer, String>> {
        
        private final ExcelFileInfo fileInfo = new ExcelFileInfo();
        private boolean headerProcessed = false;
        
        @Override
        public void invokeHeadMap(Map<Integer, String> headMap, AnalysisContext context) {
            if (!headerProcessed) {
                fileInfo.setColumnCount(headMap.size());
                fileInfo.setColumns(new ArrayList<>(headMap.values()));
                headerProcessed = true;
            }
        }
        
        @Override
        public void invoke(Map<Integer, String> rowData, AnalysisContext context) {
            fileInfo.incrementRowCount();
        }
        
        @Override
        public void doAfterAllAnalysed(AnalysisContext context) {
            // 读取完成
        }
        
        public ExcelFileInfo getFileInfo() {
            return fileInfo;
        }
    }
    
    /**
     * Excel文件信息类
     */
    public static class ExcelFileInfo {
        private int rowCount = 0;
        private int columnCount = 0;
        private List<String> columns = new ArrayList<>();
        
        public void incrementRowCount() {
            rowCount++;
        }
        
        public int getRowCount() { return rowCount; }
        public int getColumnCount() { return columnCount; }
        public List<String> getColumns() { return columns; }
        public void setColumnCount(int columnCount) { this.columnCount = columnCount; }
        public void setColumns(List<String> columns) { this.columns = columns; }
    }
}