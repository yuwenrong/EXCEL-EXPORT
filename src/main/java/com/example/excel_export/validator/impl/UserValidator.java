package com.example.excel_export.validator.impl;

import com.example.excel_export.entity.ImportTemplate;
import com.example.excel_export.entity.User;
import com.example.excel_export.validator.DataValidator;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.regex.Pattern;

/**
 * 用户数据校验器
 * 用于校验用户导入数据的正确性
 */
@Component("userValidator")
public class UserValidator implements DataValidator<User> {
    
    // 邮箱正则表达式
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );
    
    // 手机号正则表达式（中国手机号）
    private static final Pattern PHONE_PATTERN = Pattern.compile(
            "^1[3-9]\\d{9}$"
    );
    
    @Override
    public ValidationResult validate(User user, Map<String, Object> rowData, ImportTemplate template) {
        // 1. 必填字段校验
        ValidationResult requiredResult = validateRequiredFields(user, template);
        if (!requiredResult.isValid()) {
            return requiredResult;
        }
        
        // 2. 字段格式校验
        ValidationResult formatResult = validateFieldFormat(user);
        if (!formatResult.isValid()) {
            return formatResult;
        }
        
        // 3. 业务逻辑校验
        ValidationResult businessResult = validateBusinessLogic(user);
        if (!businessResult.isValid()) {
            return businessResult;
        }
        
        // 4. 自定义校验规则
        ValidationResult customResult = validateCustomRules(user, template);
        if (!customResult.isValid()) {
            return customResult;
        }
        
        return ValidationResult.success();
    }
    
    /**
     * 校验必填字段
     */
    private ValidationResult validateRequiredFields(User user, ImportTemplate template) {
        if (template.getRequiredFields() != null) {
            for (String requiredField : template.getRequiredFields()) {
                switch (requiredField.toLowerCase()) {
                    case "username":
                        if (user.getUsername() == null || user.getUsername().trim().isEmpty()) {
                            return ValidationResult.error("用户名不能为空", "USERNAME_REQUIRED");
                        }
                        break;
                    case "email":
                        if (user.getEmail() == null || user.getEmail().trim().isEmpty()) {
                            return ValidationResult.error("邮箱不能为空", "EMAIL_REQUIRED");
                        }
                        break;
                    case "age":
                        if (user.getAge() == null) {
                            return ValidationResult.error("年龄不能为空", "AGE_REQUIRED");
                        }
                        break;
                    case "department":
                        if (user.getDepartment() == null || user.getDepartment().trim().isEmpty()) {
                            return ValidationResult.error("部门不能为空", "DEPARTMENT_REQUIRED");
                        }
                        break;
                }
            }
        }
        return ValidationResult.success();
    }
    
    /**
     * 校验字段格式
     */
    private ValidationResult validateFieldFormat(User user) {
        // 校验邮箱格式
        if (user.getEmail() != null && !user.getEmail().trim().isEmpty()) {
            if (!EMAIL_PATTERN.matcher(user.getEmail()).matches()) {
                return ValidationResult.error("邮箱格式不正确", "EMAIL_FORMAT_ERROR");
            }
        }
        
        // 校验手机号格式
        if (user.getPhone() != null && !user.getPhone().trim().isEmpty()) {
            if (!PHONE_PATTERN.matcher(user.getPhone()).matches()) {
                return ValidationResult.error("手机号格式不正确", "PHONE_FORMAT_ERROR");
            }
        }
        
        // 校验年龄范围
        if (user.getAge() != null) {
            if (user.getAge() < 0 || user.getAge() > 150) {
                return ValidationResult.error("年龄必须在0-150之间", "AGE_RANGE_ERROR");
            }
        }
        
        // 校验工资范围
        if (user.getSalary() != null) {
            if (user.getSalary() < 0 || user.getSalary() > 1000000) {
                return ValidationResult.error("工资必须在0-1000000之间", "SALARY_RANGE_ERROR");
            }
        }
        
        return ValidationResult.success();
    }
    
    /**
     * 校验业务逻辑
     */
    private ValidationResult validateBusinessLogic(User user) {
        // 用户名长度校验
        if (user.getUsername() != null) {
            if (user.getUsername().length() < 2 || user.getUsername().length() > 50) {
                return ValidationResult.error("用户名长度必须在2-50个字符之间", "USERNAME_LENGTH_ERROR");
            }
            
            // 用户名只能包含中英文、数字、下划线
            if (!Pattern.compile("^[\\u4e00-\\u9fa5a-zA-Z0-9_]+$").matcher(user.getUsername()).matches()) {
                return ValidationResult.error("用户名只能包含中英文、数字、下划线", "USERNAME_FORMAT_ERROR");
            }
        }
        
        // 部门名称校验
        if (user.getDepartment() != null) {
            String[] validDepartments = {"技术部", "市场部", "人事部", "财务部", "运营部", "产品部"};
            boolean isValidDepartment = false;
            for (String validDept : validDepartments) {
                if (validDept.equals(user.getDepartment())) {
                    isValidDepartment = true;
                    break;
                }
            }
            if (!isValidDepartment) {
                return ValidationResult.error("部门必须是：技术部、市场部、人事部、财务部、运营部、产品部之一", "DEPARTMENT_INVALID");
            }
        }
        
        return ValidationResult.success();
    }
    
    /**
     * 校验自定义规则
     */
    private ValidationResult validateCustomRules(User user, ImportTemplate template) {
        if (template.getValidationRules() != null) {
            for (Map.Entry<String, String> rule : template.getValidationRules().entrySet()) {
                ValidationResult result = validateCustomRule(user, rule.getKey(), rule.getValue());
                if (!result.isValid()) {
                    return result;
                }
            }
        }
        return ValidationResult.success();
    }
    
    /**
     * 校验单个自定义规则
     */
    private ValidationResult validateCustomRule(User user, String fieldName, String rule) {
        switch (fieldName.toLowerCase()) {
            case "username":
                return validateUsernameRule(user.getUsername(), rule);
            case "age":
                return validateAgeRule(user.getAge(), rule);
            case "salary":
                return validateSalaryRule(user.getSalary(), rule);
            case "email":
                return validateEmailRule(user.getEmail(), rule);
            default:
                return ValidationResult.success();
        }
    }
    
    /**
     * 校验用户名自定义规则
     */
    private ValidationResult validateUsernameRule(String username, String rule) {
        if (username == null) return ValidationResult.success();
        
        if ("no_numbers".equals(rule)) {
            if (Pattern.compile("\\d").matcher(username).find()) {
                return ValidationResult.error("用户名不能包含数字", "USERNAME_NO_NUMBERS");
            }
        } else if ("no_underscore".equals(rule)) {
            if (username.contains("_")) {
                return ValidationResult.error("用户名不能包含下划线", "USERNAME_NO_UNDERSCORE");
            }
        }
        
        return ValidationResult.success();
    }
    
    /**
     * 校验年龄自定义规则
     */
    private ValidationResult validateAgeRule(Integer age, String rule) {
        if (age == null) return ValidationResult.success();
        
        if (rule.startsWith("min:")) {
            int minAge = Integer.parseInt(rule.substring(4));
            if (age < minAge) {
                return ValidationResult.error("年龄不能小于" + minAge, "AGE_MIN_ERROR");
            }
        } else if (rule.startsWith("max:")) {
            int maxAge = Integer.parseInt(rule.substring(4));
            if (age > maxAge) {
                return ValidationResult.error("年龄不能大于" + maxAge, "AGE_MAX_ERROR");
            }
        }
        
        return ValidationResult.success();
    }
    
    /**
     * 校验工资自定义规则
     */
    private ValidationResult validateSalaryRule(Double salary, String rule) {
        if (salary == null) return ValidationResult.success();
        
        if (rule.startsWith("min:")) {
            double minSalary = Double.parseDouble(rule.substring(4));
            if (salary < minSalary) {
                return ValidationResult.error("工资不能小于" + minSalary, "SALARY_MIN_ERROR");
            }
        } else if (rule.startsWith("max:")) {
            double maxSalary = Double.parseDouble(rule.substring(4));
            if (salary > maxSalary) {
                return ValidationResult.error("工资不能大于" + maxSalary, "SALARY_MAX_ERROR");
            }
        }
        
        return ValidationResult.success();
    }
    
    /**
     * 校验邮箱自定义规则
     */
    private ValidationResult validateEmailRule(String email, String rule) {
        if (email == null) return ValidationResult.success();
        
        if ("company_email".equals(rule)) {
            if (!email.endsWith("@company.com")) {
                return ValidationResult.error("必须是公司邮箱（@company.com）", "EMAIL_COMPANY_ERROR");
            }
        }
        
        return ValidationResult.success();
    }
    
    @Override
    public Class<User> getSupportedEntityClass() {
        return User.class;
    }
}