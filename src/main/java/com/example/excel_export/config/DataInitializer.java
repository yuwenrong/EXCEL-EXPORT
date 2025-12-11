package com.example.excel_export.config;

import com.example.excel_export.entity.ExportConfig;
import com.example.excel_export.entity.ExportTemplate;
import com.example.excel_export.entity.User;
import com.example.excel_export.service.ExportConfigService;
import com.example.excel_export.service.TemplateExportService;
import com.example.excel_export.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private ExportConfigService exportConfigService;
    
    @Autowired
    private TemplateExportService templateExportService;
    
    @Override
    public void run(String... args) throws Exception {
        // 检查是否已有数据
        if (userService.getAllUsers().isEmpty()) {
            initializeSampleData();
        }
        
        if (exportConfigService.getAllConfigs().isEmpty()) {
            initializeExportConfigs();
        }
        
        if (templateExportService.getAllActiveTemplates().isEmpty()) {
            initializeExportTemplates();
        }
    }
    
    private void initializeSampleData() {
        List<User> sampleUsers = Arrays.asList(
            new User("张三", "zhangsan@example.com", "13800138001", 25, "北京市朝阳区建国路88号", "技术部", 8000.0),
            new User("李四", "lisi@example.com", "13800138002", 30, "北京市海淀区中关村大街1号", "市场部", 9000.0),
            new User("王五", "wangwu@example.com", "13800138003", 28, "北京市西城区金融街25号", "人事部", 7000.0),
            new User("赵六", "zhaoliu@example.com", "13800138004", 32, "北京市东城区王府井大街138号", "财务部", 8500.0),
            new User("钱七", "qianqi@example.com", "13800138005", 27, "北京市丰台区南三环西路16号", "技术部", 7500.0),
            new User("孙八", "sunba@example.com", "13800138006", 29, "北京市石景山区石景山路68号", "市场部", 8200.0),
            new User("周九", "zhoujiu@example.com", "13800138007", 26, "北京市通州区新华大街88号", "人事部", 6800.0),
            new User("吴十", "wushi@example.com", "13800138008", 31, "北京市昌平区回龙观东大街118号", "技术部", 9200.0)
        );
        
        for (User user : sampleUsers) {
            userService.saveUser(user);
        }
        
        System.out.println("初始化了 " + sampleUsers.size() + " 条用户数据");
    }
    
    private void initializeExportConfigs() {
        // 用户完整信息导出配置
        ExportConfig userFullConfig = new ExportConfig();
        userFullConfig.setEntityName("User");
        userFullConfig.setTableName("users");
        userFullConfig.setFields(Arrays.asList("id", "username", "email", "phone", "age", "address", "department", "salary", "createTime", "updateTime"));
        userFullConfig.setDescription("用户完整信息导出配置");
        userFullConfig.setIsActive(true);
        exportConfigService.saveConfig(userFullConfig);
        
        // 用户基本信息导出配置
        ExportConfig userBasicConfig = new ExportConfig();
        userBasicConfig.setEntityName("UserBasic");
        userBasicConfig.setTableName("users");
        userBasicConfig.setFields(Arrays.asList("id", "username", "email", "phone", "department"));
        userBasicConfig.setDescription("用户基本信息导出配置");
        userBasicConfig.setIsActive(true);
        exportConfigService.saveConfig(userBasicConfig);
        
        // 用户薪资信息导出配置
        ExportConfig userSalaryConfig = new ExportConfig();
        userSalaryConfig.setEntityName("UserSalary");
        userSalaryConfig.setTableName("users");
        userSalaryConfig.setFields(Arrays.asList("id", "username", "department", "salary"));
        userSalaryConfig.setDescription("用户薪资信息导出配置");
        userSalaryConfig.setIsActive(true);
        exportConfigService.saveConfig(userSalaryConfig);
        
        System.out.println("初始化了 3 个导出配置");
    }
    
    private void initializeExportTemplates() {
        // 用户基本信息模板
        ExportTemplate userBasicTemplate = new ExportTemplate();
        userBasicTemplate.setTemplateName("用户基本信息");
        userBasicTemplate.setTemplateCode("USER_BASIC");
        userBasicTemplate.setEntityClass("com.example.excel_export.entity.User");
        userBasicTemplate.setFields(Arrays.asList("id", "username", "email", "phone", "department"));
        userBasicTemplate.setDescription("用户基本信息导出模板，包含ID、用户名、邮箱、电话和部门");
        templateExportService.createTemplate(userBasicTemplate);
        
        // 用户薪资信息模板
        ExportTemplate userSalaryTemplate = new ExportTemplate();
        userSalaryTemplate.setTemplateName("用户薪资信息");
        userSalaryTemplate.setTemplateCode("USER_SALARY");
        userSalaryTemplate.setEntityClass("com.example.excel_export.entity.User");
        userSalaryTemplate.setFields(Arrays.asList("id", "username", "department", "salary"));
        userSalaryTemplate.setDescription("用户薪资信息导出模板，包含ID、用户名、部门和薪资");
        templateExportService.createTemplate(userSalaryTemplate);
        
        // 用户完整信息模板
        ExportTemplate userFullTemplate = new ExportTemplate();
        userFullTemplate.setTemplateName("用户完整信息");
        userFullTemplate.setTemplateCode("USER_FULL");
        userFullTemplate.setEntityClass("com.example.excel_export.entity.User");
        userFullTemplate.setFields(Arrays.asList("id", "username", "email", "phone", "age", "address", "department", "salary", "createTime", "updateTime"));
        userFullTemplate.setDescription("用户完整信息导出模板，包含所有用户信息字段");
        templateExportService.createTemplate(userFullTemplate);
        
        System.out.println("初始化了 3 个导出模板");
    }
}