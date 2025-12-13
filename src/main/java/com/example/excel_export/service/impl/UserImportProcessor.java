package com.example.excel_export.service.impl;

import com.example.excel_export.entity.ImportTemplate;
import com.example.excel_export.entity.User;
import com.example.excel_export.repository.UserRepository;
import com.example.excel_export.service.ImportDataProcessor;
import com.example.excel_export.validator.DataValidator;
import com.example.excel_export.validator.impl.UserValidator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 用户数据导入处理器
 */
@Component
public class UserImportProcessor implements ImportDataProcessor<User> {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private UserValidator userValidator;
    
    @Override
    public Class<User> getSupportedEntityClass() {
        return User.class;
    }
    
    @Override
    public DataValidator<User> getDataValidator() {
        return userValidator;
    }
    
    @Override
    @Transactional
    public int batchSave(List<User> entities) {
        if (entities == null || entities.isEmpty()) {
            return 0;
        }
        
        try {
            // 批量保存用户数据
            userRepository.saveAll(entities);
            return entities.size();
        } catch (Exception e) {
            throw new RuntimeException("批量保存用户数据失败: " + e.getMessage(), e);
        }
    }
    
    @Override
    public User convertToEntity(Map<String, Object> rowData, ImportTemplate template) {
        try {
            User user = new User();
            
            // 遍历所有数据字段
            for (Map.Entry<String, Object> entry : rowData.entrySet()) {
                String fieldName = entry.getKey();
                Object value = entry.getValue();
                
                if (value != null) {
                    // 转换数据类型并设置到实体
                    setEntityProperty(user, fieldName, value);
                }
            }
            
            // 设置创建时间
            user.setCreateTime(LocalDateTime.now());
            user.setUpdateTime(LocalDateTime.now());
            
            return user;
            
        } catch (Exception e) {
            throw new RuntimeException("数据转换失败: " + e.getMessage(), e);
        }
    }
    
    @Override
    public int getBatchSize() {
        return 200; // 每批200条
    }
    
    @Override
    public void beforeProcess(ImportTemplate template) {
        System.out.println("开始处理用户数据导入，模板: " + template.getTemplateName());
    }
    
    @Override
    public void afterProcess(ImportTemplate template, int successCount, int failCount) {
        System.out.println("用户数据导入完成，成功: " + successCount + ", 失败: " + failCount);
    }
    
    /**
     * 设置实体属性
     */
    private void setEntityProperty(User user, String fieldName, Object value) {
        try {
            String methodName = "set" + fieldName.substring(0, 1).toUpperCase() + fieldName.substring(1);
            
            // 根据字段类型进行转换
            Class<?> paramType = getParameterType(user.getClass(), methodName);
            Object convertedValue = convertValue(value, paramType);
            
            Method setter = user.getClass().getMethod(methodName, paramType);
            setter.invoke(user, convertedValue);
            
        } catch (Exception e) {
            // 转换失败时记录警告，但不中断处理
            System.err.println("设置属性失败: " + fieldName + " = " + value + ", 错误: " + e.getMessage());
        }
    }
    
    /**
     * 获取方法参数类型
     */
    private Class<?> getParameterType(Class<?> entityClass, String methodName) {
        try {
            Method[] methods = entityClass.getMethods();
            for (Method method : methods) {
                if (method.getName().equals(methodName) && method.getParameterCount() == 1) {
                    return method.getParameterTypes()[0];
                }
            }
        } catch (Exception e) {
            // 忽略异常
        }
        return String.class; // 默认返回String类型
    }
    
    /**
     * 转换值类型
     */
    private Object convertValue(Object value, Class<?> targetType) {
        if (value == null) {
            return null;
        }
        
        String stringValue = value.toString().trim();
        if (stringValue.isEmpty()) {
            return null;
        }
        
        try {
            if (targetType == String.class) {
                return stringValue;
            } else if (targetType == Integer.class || targetType == int.class) {
                return Integer.parseInt(stringValue);
            } else if (targetType == Long.class || targetType == long.class) {
                return Long.parseLong(stringValue);
            } else if (targetType == Double.class || targetType == double.class) {
                return Double.parseDouble(stringValue);
            } else if (targetType == Boolean.class || targetType == boolean.class) {
                return Boolean.parseBoolean(stringValue);
            } else {
                return stringValue; // 默认返回字符串
            }
        } catch (NumberFormatException e) {
            System.err.println("数字格式转换失败: " + stringValue + " -> " + targetType.getSimpleName());
            return stringValue; // 转换失败时返回原字符串
        }
    }
}