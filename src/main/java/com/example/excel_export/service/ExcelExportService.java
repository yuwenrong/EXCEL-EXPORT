package com.example.excel_export.service;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.write.metadata.style.WriteCellStyle;
import com.alibaba.excel.write.metadata.style.WriteFont;
import com.alibaba.excel.write.style.HorizontalCellStyleStrategy;
import com.example.excel_export.entity.ExportConfig;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.springframework.stereotype.Service;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.lang.reflect.Field;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Service
public class ExcelExportService {
    
    public <T> void exportToExcel(List<T> dataList, ExportConfig config, HttpServletResponse response) throws IOException {
        // 设置响应头
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        String fileName = URLEncoder.encode(config.getEntityName() + "_" + System.currentTimeMillis(), StandardCharsets.UTF_8.toString());
        response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");
        
        // 转换数据格式
        List<List<Object>> exportData = convertDataForExport(dataList, config.getFields());
        
        // 创建表头
        List<List<String>> head = createHead(config.getFields());
        
        // 设置样式策略
        HorizontalCellStyleStrategy styleStrategy = createStyleStrategy();
        
        // 写入Excel
        EasyExcel.write(response.getOutputStream())
                .head(head)
                .registerWriteHandler(styleStrategy)
                .sheet(config.getEntityName())
                .doWrite(exportData);
    }
    
    private List<List<String>> createHead(List<String> fields) {
        List<List<String>> head = new ArrayList<>();
        for (String field : fields) {
            List<String> headColumn = new ArrayList<>();
            headColumn.add(field);
            head.add(headColumn);
        }
        return head;
    }
    
    private <T> List<List<Object>> convertDataForExport(List<T> dataList, List<String> fields) {
        List<List<Object>> exportData = new ArrayList<>();
        
        for (T data : dataList) {
            List<Object> row = new ArrayList<>();
            for (String field : fields) {
                Object value = getFieldValue(data, field);
                row.add(value != null ? value.toString() : "");
            }
            exportData.add(row);
        }
        
        return exportData;
    }
    
    private Object getFieldValue(Object obj, String fieldName) {
        try {
            // 首先尝试直接获取字段
            Field field = getField(obj.getClass(), fieldName);
            if (field != null) {
                field.setAccessible(true);
                return field.get(obj);
            }
            
            // 如果找不到字段，尝试转换为getter方法
            String getterName = "get" + fieldName.substring(0, 1).toUpperCase() + fieldName.substring(1);
            try {
                java.lang.reflect.Method method = obj.getClass().getMethod(getterName);
                return method.invoke(obj);
            } catch (NoSuchMethodException e) {
                // 尝试boolean类型的is方法
                getterName = "is" + fieldName.substring(0, 1).toUpperCase() + fieldName.substring(1);
                java.lang.reflect.Method method = obj.getClass().getMethod(getterName);
                return method.invoke(obj);
            }
        } catch (Exception e) {
            return "";
        }
    }
    
    private Field getField(Class<?> clazz, String fieldName) {
        try {
            return clazz.getDeclaredField(fieldName);
        } catch (NoSuchFieldException e) {
            Class<?> superClass = clazz.getSuperclass();
            if (superClass != null) {
                return getField(superClass, fieldName);
            }
            return null;
        }
    }
    
    private HorizontalCellStyleStrategy createStyleStrategy() {
        // 头部样式
        WriteCellStyle headWriteCellStyle = new WriteCellStyle();
        headWriteCellStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        
        WriteFont headWriteFont = new WriteFont();
        headWriteFont.setBold(true);
        headWriteCellStyle.setWriteFont(headWriteFont);
        headWriteCellStyle.setHorizontalAlignment(HorizontalAlignment.CENTER);
        
        // 内容样式
        WriteCellStyle contentWriteCellStyle = new WriteCellStyle();
        contentWriteCellStyle.setHorizontalAlignment(HorizontalAlignment.LEFT);
        
        return new HorizontalCellStyleStrategy(headWriteCellStyle, contentWriteCellStyle);
    }
}