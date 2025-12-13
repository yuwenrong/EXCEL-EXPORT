# Excel通用导出功能

这是一个基于Spring Boot的通用Excel导出功能，支持配置化的字段导出和动态查询。

## 功能特性

### 导出功能
1. **通用导出**：支持导出不同的对象模型
2. **配置化字段**：可以配置需要导出的字段
3. **动态查询**：支持条件过滤数据
4. **多种导出方式**：支持简单字段导出、基于配置的导出和基于模板的导出
5. **模板管理**：支持创建、更新、删除导出模板
6. **通用动态导出**：支持任意实体的动态字段导出，无需预先创建模板
7. **模板字段过滤**：支持基于模板的字段过滤导出，灵活性更高

### 导入功能
8. **基于模板导入**：支持通过不同的业务模板导入数据
9. **数据校验**：全面的数据校验，包括必填字段、格式校验、业务逻辑校验
10. **同步/异步导入**：支持同步和异步两种导入方式
11. **异常处理**：完整的异常记录和错误文件生成
12. **导入日志**：详细的导入过程记录，支持状态查询和错误下载

### 技术特性
13. **EasyExcel框架**：使用阿里巴巴EasyExcel框架，性能更优
14. **美观的Excel格式**：自动格式化Excel样式

## 技术栈

- Spring Boot 4.0.0
- Spring Data JPA
- MySQL 8.0
- Apache POI (Excel处理)
- Java 17

## 项目结构

```
src/main/java/com/example/excel_export/
├── config/
│   └── DataInitializer.java          # 数据初始化
├── controller/
│   ├── ExportController.java         # 导出控制器
│   ├── TemplateExportController.java # 模板导出控制器
│   ├── DynamicExportController.java  # 通用动态导出控制器
│   └── DynamicImportController.java  # 通用动态导入控制器
├── dto/
│   ├── DynamicExportRequest.java     # 通用导出请求DTO
│   ├── ImportRequest.java           # 导入请求DTO
│   └── ImportResult.java           # 导入结果DTO
├── entity/
│   ├── ExportConfig.java             # 导出配置实体
│   ├── ExportTemplate.java           # 导出模板实体
│   ├── ImportTemplate.java           # 导入模板实体
│   ├── ImportLog.java               # 导入日志实体
│   └── User.java                   # 用户实体示例
├── repository/
│   ├── ExportConfigRepository.java   # 导出配置仓库
│   ├── ExportTemplateRepository.java # 导出模板仓库
│   ├── ImportTemplateRepository.java # 导入模板仓库
│   ├── ImportLogRepository.java     # 导入日志仓库
│   └── UserRepository.java         # 用户仓库
├── service/
│   ├── ExcelExportService.java       # Excel导出服务
│   ├── ExportConfigService.java      # 导出配置服务
│   ├── TemplateExportService.java     # 模板导出服务
│   ├── DynamicExportService.java     # 通用动态导出服务
│   ├── DynamicImportService.java     # 通用动态导入服务
│   ├── ImportTemplateService.java     # 导入模板服务
│   ├── UserService.java              # 用户服务
│   ├── ExportDataService.java         # 数据服务接口
│   └── impl/
│       └── UserExportDataServiceImpl.java # 用户数据服务实现
└── validator/
    ├── DataValidator.java           # 数据校验器接口
    └── impl/
        └── UserValidator.java      # 用户数据校验器实现
```

## 快速开始

### 1. 数据库配置

修改 `src/main/resources/application.properties` 中的数据库连接信息：

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/excel_export?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
spring.datasource.username=root
spring.datasource.password=your_password
```

### 2. 创建数据库

```sql
CREATE DATABASE excel_export CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### 3. 运行应用

```bash
mvn spring-boot:run
```

应用启动后，会自动创建表结构并初始化示例数据。

### 4. 访问测试页面

打开浏览器访问：`http://localhost:8080`

## API接口说明

### 1. 初始化示例数据

```http
GET /api/export/sample-data
```

### 2. 简单用户导出

```http
GET /api/export/users?fields=id,username,email,department&username=张&department=技术部
```

参数说明：
- `fields`：导出字段（逗号分隔，为空则使用默认字段）
- `username`：用户名过滤（模糊查询）
- `email`：邮箱过滤（模糊查询）
- `department`：部门过滤（模糊查询）

### 3. 获取所有导出配置

```http
GET /api/export/config
```

### 4. 获取指定实体的导出配置

```http
GET /api/export/config/{entityName}
```

### 5. 创建导出配置

```http
POST /api/export/config
Content-Type: application/json

{
  "entityName": "User",
  "tableName": "users",
  "fields": ["id", "username", "email", "department"],
  "description": "用户基本信息导出配置",
  "isActive": true
}
```

### 6. 基于配置导出

```http
POST /api/export/users/by-config
Content-Type: application/json

{
  "entityName": "User",
  "conditions": {
    "username": "张",
    "department": "技术部"
  }
}
```

### 7. 模板导出功能

#### 获取所有导出模板

```http
GET /api/template-export/templates
```

#### 根据模板导出数据

```http
POST /api/template-export/export
Content-Type: application/json

{
  "templateCode": "USER_BASIC",
  "conditions": {
    "username": "张",
    "department": "技术部"
  }
}
```

#### 创建导出模板

```http
POST /api/template-export/templates
Content-Type: application/json

{
  "templateName": "用户基本信息",
  "templateCode": "USER_BASIC",
  "entityClass": "com.example.excel_export.entity.User",
  "fields": ["id", "username", "email", "phone", "department"],
  "description": "用户基本信息导出模板",
  "isActive": true
}
```

#### 更新导出模板

```http
PUT /api/template-export/templates/{id}
Content-Type: application/json

{
  "templateName": "用户基本信息",
  "templateCode": "USER_BASIC",
  "entityClass": "com.example.excel_export.entity.User",
  "fields": ["id", "username", "email", "department"],
  "description": "更新后的描述",
  "isActive": true
}
```

#### 删除导出模板

```http
DELETE /api/template-export/templates/{id}
```

#### 初始化示例模板

```http
POST /api/template-export/init-templates
```

## 通用动态导出功能

### 核心特性

通用动态导出是系统的核心功能，它解决了传统模板系统需要预先创建大量模板的问题，实现了真正的**任意实体、任意字段组合**的动态导出。

**优势：**
- 🎯 **真正的通用性**：支持任意实体类型，无需为每个实体定制代码
- 🔄 **动态字段选择**：支持 \(2^n\) 种字段组合（n为字段数）
- 🚀 **零配置扩展**：新增实体只需实现ExportDataService接口即可
- 📝 **简单易用**：单个API支持所有导出场景

### 8. 通用动态导出 - POST方式

#### 基于实体的导出
```http
POST /api/export/dynamic/export
Content-Type: application/json

{
  "entityClass": "com.example.excel_export.entity.User",
  "fields": ["username", "age", "salary"],
  "conditions": {
    "username": "张",
    "department": "技术部"
  },
  "fileName": "用户信息",
  "description": "用户基本信息导出"
}
```

#### 基于模板的导出（支持字段过滤）
```http
POST /api/export/dynamic/export
Content-Type: application/json

{
  "templateCode": "USER_FULL",
  "fields": ["username", "age", "salary"],
  "conditions": {
    "department": "技术部"
  },
  "fileName": "用户薪资信息",
  "description": "从完整模板中导出用户薪资相关字段"
}
```

**字段过滤说明：**
- 当提供 `templateCode` 时，`fields` 参数作为过滤器
- 只导出模板中存在的且在 `fields` 中指定的字段
- 如果 `fields` 为空，则导出模板中的所有字段

### 9. 通用动态导出 - GET方式

```http
GET /api/export/dynamic/export?entityClass=com.example.excel_export.entity.User&fields=username,age,salary&conditions=username:张,department:技术部&fileName=用户信息
```

**参数说明：**
- `entityClass`：实体类全限定名（必填）
- `fields`：导出字段（可选，逗号分隔，不填则导出所有字段）
- `conditions`：查询条件（可选，格式key:value，逗号分隔）
- `fileName`：文件名（可选，默认使用实体名+时间戳）
- `description`：导出描述（可选）

### 10. 获取支持的所有实体类型

```http
GET /api/export/dynamic/entities
```

**响应示例：**
```json
{
  "com.example.excel_export.entity.User": "User"
}
```

### 11. 获取指定实体的可用字段

```http
GET /api/export/dynamic/fields/com.example.excel_export.entity.User
```

**响应示例：**
```json
["address", "age", "createTime", "department", "email", "id", "phone", "salary", "updateTime", "username"]
```

### 12. 获取导出API使用示例

```http
GET /api/export/dynamic/examples
```

### 13. 获取所有可用模板信息

```http
GET /api/export/dynamic/templates
```

### 14. 获取指定模板的字段列表

```http
GET /api/export/dynamic/template-fields/{templateCode}
```

**示例：**
```http
GET /api/export/dynamic/template-fields/USER_FULL
```

**响应示例：**
```json
["id", "username", "email", "phone", "age", "address", "department", "salary", "createTime", "updateTime"]
```

## 通用动态导入功能

### 核心特性

通用动态导入系统提供了完整的数据导入解决方案：

- 🎯 **模板驱动**：通过配置模板实现不同业务数据导入
- 🔍 **多层校验**：必填字段、格式校验、业务逻辑、自定义规则
- ⚡ **性能优化**：支持同步/异步导入，批量处理
- 📊 **异常处理**：完整的错误记录和错误文件生成
- 📋 **导入日志**：详细的导入过程记录

### 15. 上传文件导入

```http
POST /api/import/dynamic/upload
Content-Type: multipart/form-data
```

**请求参数：**
- `file`：Excel文件（必填）
- `templateCode`：导入模板代码（必填）
- `importMode`：导入方式，SYNC/ASYNC（可选，默认SYNC）
- `skipErrors`：是否跳过错误，true/false（可选，默认true）
- `batchSize`：批量处理大小（可选，默认1000）
- `createdBy`：创建者（可选）

**示例：**
```bash
curl -X POST http://localhost:8080/api/import/dynamic/upload \
  -F "file=@users.xlsx" \
  -F "templateCode=USER_BASIC" \
  -F "importMode=SYNC" \
  -F "skipErrors=true" \
  -F "createdBy=admin"
```

### 16. 查询导入状态

```http
GET /api/import/dynamic/status/{logId}
```

### 17. 获取导入日志列表

```http
GET /api/import/dynamic/logs?templateCode=USER_BASIC&createdBy=admin
```

### 18. 下载错误文件

```http
GET /api/import/dynamic/error-file/{fileName}
```

### 19. 获取导入模板列表

```http
GET /api/import/dynamic/templates
```

### 20. 获取导入模板详情

```http
GET /api/import/dynamic/template/{templateCode}
```

### 21. 获取导入API使用示例

```http
GET /api/import/dynamic/examples
```

## 使用示例

### 1. 导出所有用户的基本信息

```http
GET /api/export/users
```

### 2. 导出指定字段的用户信息

```http
GET /api/export/users?fields=username,email,salary
```

### 3. 导出技术部用户信息

```http
GET /api/export/users?department=技术部
```

### 4. 创建自定义导出配置

```bash
curl -X POST http://localhost:8080/api/export/config \
  -H "Content-Type: application/json" \
  -d '{
    "entityName": "UserCustom",
    "tableName": "users",
    "fields": ["username", "email", "phone", "salary"],
    "description": "自定义用户导出配置",
    "isActive": true
  }'
```

### 5. 使用自定义配置导出

```bash
curl -X POST http://localhost:8080/api/export/users/by-config \
  -H "Content-Type: application/json" \
  -d '{
    "entityName": "UserCustom",
    "conditions": {
      "department": "技术部"
    }
  }' \
  --output custom_export.xlsx
```

### 6. 通用动态导出 - 只导出用户名和年龄

```bash
curl -X POST http://localhost:8080/api/export/dynamic/export \
  -H "Content-Type: application/json" \
  -d '{
    "entityClass": "com.example.excel_export.entity.User",
    "fields": ["username", "age"]
  }' \
  --output simple_user.xlsx
```

### 7. 通用动态导出 - 导出用户名、年龄、工资、日期

```bash
curl -X POST http://localhost:8080/api/export/dynamic/export \
  -H "Content-Type: application/json" \
  -d '{
    "entityClass": "com.example.excel_export.entity.User",
    "fields": ["username", "age", "salary", "createTime"],
    "conditions": {
      "department": "技术部"
    },
    "fileName": "技术部用户薪资信息"
  }' \
  --output tech_department_users.xlsx
```

### 8. 通用动态导出 - 导出所有字段

```bash
curl -X POST http://localhost:8080/api/export/dynamic/export \
  -H "Content-Type: application/json" \
  -d '{
    "entityClass": "com.example.excel_export.entity.User"
  }' \
  --output all_users.xlsx
```

### 9. GET方式动态导出

```bash
curl "http://localhost:8080/api/export/dynamic/export?entityClass=com.example.excel_export.entity.User&fields=username,age,salary&conditions=department:技术部&fileName=技术部用户" \
  --output get_users.xlsx
```

### 10. 基于模板的字段过滤导出 - 只导出模板中的指定字段

```bash
# 从USER_FULL模板中只导出用户名和年龄
curl -X POST http://localhost:8080/api/export/dynamic/export \
  -H "Content-Type: application/json" \
  -d '{
    "templateCode": "USER_FULL",
    "fields": ["username", "age"],
    "fileName": "用户基本信息"
  }' \
  --output filtered_users.xlsx
```

### 11. 基于模板的字段过滤导出 - 从完整模板导出薪资信息

```bash
# 从USER_FULL模板中只导出薪资相关字段
curl -X POST http://localhost:8080/api/export/dynamic/export \
  -H "Content-Type: application/json" \
  -d '{
    "templateCode": "USER_FULL",
    "fields": ["username", "department", "salary"],
    "conditions": {
      "department": "技术部"
    },
    "fileName": "技术部薪资信息"
  }' \
  --output salary_report.xlsx
```

### 12. 基于模板导出所有模板字段

```bash
# 导出USER_FULL模板的所有字段
curl -X POST http://localhost:8080/api/export/dynamic/export \
  -H "Content-Type: application/json" \
  -d '{
    "templateCode": "USER_FULL",
    "conditions": {
      "department": "技术部"
    },
    "fileName": "技术部完整信息"
  }' \
  --output full_info.xlsx
```

### 13. 基于模板同步导入用户基本信息

```bash
# 同步导入，遇到错误停止
curl -X POST http://localhost:8080/api/import/dynamic/upload \
  -F "file=@user_basic.xlsx" \
  -F "templateCode=USER_BASIC" \
  -F "importMode=SYNC" \
  -F "skipErrors=false" \
  -F "createdBy=admin"
```

### 14. 基于模板异步导入用户完整信息

```bash
# 异步导入，跳过错误继续处理
curl -X POST http://localhost:8080/api/import/dynamic/upload \
  -F "file=@user_full.xlsx" \
  -F "templateCode=USER_FULL" \
  -F "importMode=ASYNC" \
  -F "skipErrors=true" \
  -F "batchSize=500" \
  -F "createdBy=admin"
```

### 15. 查询导入状态和下载错误文件

```bash
# 查询导入状态
curl http://localhost:8080/api/import/dynamic/status/1

# 下载错误文件（如果有）
curl -O http://localhost:8080/api/import/dynamic/error-file/USER_FULL_errors_1702275600000.csv
```

## 系统架构设计

### 导出系统分层架构

```
┌─────────────────────────────────────────────────────────────────┐
│                        控制器层 (Controller Layer)                │
│  ┌─────────────────┐ ┌─────────────────┐ ┌─────────────────┐    │
│  │ ExportController│ │TemplateExport   │ │DynamicExport    │    │
│  │                 │ │Controller       │ │Controller       │    │
│  └─────────────────┘ └─────────────────┘ └─────────────────┘    │
└─────────────────────────────────────────────────────────────────┘
                                │
┌─────────────────────────────────────────────────────────────────┐
│                        服务层 (Service Layer)                   │
│  ┌─────────────────┐ ┌─────────────────┐ ┌─────────────────┐    │
│  │ExcelExport      │ │TemplateExport   │ │DynamicExport    │    │
│  │Service          │ │Service          │ │Service          │    │
│  └─────────────────┘ └─────────────────┘ └─────────────────┘    │
└─────────────────────────────────────────────────────────────────┘
                                │
┌─────────────────────────────────────────────────────────────────┐
│                     数据服务层 (Data Service Layer)              │
│           ExportDataService Interface                          │
│  ┌─────────────────────────────────────────────────────────┐    │
│  │              ┌─────────────────┐                        │    │
│  │              │UserExportData   │                        │    │
│  │              │ServiceImpl      │                        │    │
│  │              └─────────────────┘                        │    │
│  └─────────────────────────────────────────────────────────┘    │
└─────────────────────────────────────────────────────────────────┘
```

### 核心组件

1. **DynamicExportController**：通用动态导出控制器，支持任意实体的动态字段导出
2. **DynamicExportService**：通用动态导出服务，处理实体类型识别和数据服务获取
3. **DynamicExportRequest**：通用导出请求DTO，封装导出参数
4. **ExportDataService**：通用数据服务接口，支持不同实体的数据查询
5. **TemplateExportService**：模板导出服务，处理预设模板的导出业务逻辑
6. **ExcelExportService**：Excel导出核心服务，处理Excel文件生成

### 系统优势

#### 通用动态导出系统
- 🎯 **真正的通用性**：一套API支持所有实体的所有字段组合
- 🔄 **动态字段选择**：无需预创建模板，支持 \(2^n\) 种字段组合
- 🚀 **零配置扩展**：新增实体只需实现ExportDataService接口
- 📝 **简单易用**：单个API接口解决所有导出需求

#### 模板系统（补充作用）
- 📋 **预设常用模板**：为高频使用的字段组合提供快速选择
- 🔒 **标准化管理**：对常用的导出场景进行标准化管控
- 👥 **权限控制**：可以为不同用户角色分配不同的导出模板
- 📊 **统计分析**：便于统计和分析常用的导出场景

### 使用场景建议

| 场景类型 | 推荐方式 | 原因 |
|---------|---------|------|
| 临时导出、字段组合多变 | 通用动态导出（基于实体） | 灵活性最高，无需预配置 |
| 固定的常规导出需求 | 模板导出 | 标准化管理，用户体验好 |
| 模板基础上的字段过滤 | 通用动态导出（基于模板） | 结合模板管理的优势和字段过滤的灵活性 |
| 用户自定义导出 | 通用动态导出 | 支持任意字段组合 |
| 系统集成导出 | 通用动态导出 | API统一，集成简单 |

### 模板字段过滤逻辑

当使用基于模板的导出时，字段处理逻辑如下：

```
模板字段: [A, B, C, D, E]
请求字段: [A, C, E, F]
导出结果: [A, C, E]  # 只导出模板中存在的且在请求中的字段
```

**优势：**
- ✅ **安全性**：确保不会导出模板之外的字段
- ✅ **灵活性**：同一模板可以满足不同的导出需求
- ✅ **管理性**：统一的模板管理，减少配置重复
- ✅ **易用性**：用户无需记住所有字段名，只需要了解模板

## 扩展新实体

要支持导出其他实体，需要：

### 方法一：使用模板系统（推荐）

1. 创建新的实体类（例如：Product.java）
2. 创建对应的Repository接口
3. 实现ExportDataService接口（例如：ProductExportDataServiceImpl）
4. 创建导出模板（通过API或管理界面）
5. 无需修改Controller代码

### 示例：添加产品实体导出

```java
// 1. 创建Product实体
@Entity
@Table(name = "products")
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String category;
    private Double price;
    private String description;
    // getter和setter方法...
}

// 2. 创建Repository
@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    @Query("SELECT p FROM Product p WHERE " +
           "(:name IS NULL OR p.name LIKE %:name%) AND " +
           "(:category IS NULL OR p.category LIKE %:category%)")
    List<Product> findByConditions(@Param("name") String name, 
                                   @Param("category") String category);
}

// 3. 实现ExportDataService接口
@Service("productExportDataService")
public class ProductExportDataServiceImpl implements ExportDataService<Product> {
    
    @Autowired
    private ProductRepository productRepository;
    
    @Override
    public List<Product> findByConditions(Map<String, Object> conditions) {
        if (conditions == null || conditions.isEmpty()) {
            return findAll();
        }
        
        String name = (String) conditions.get("name");
        String category = (String) conditions.get("category");
        
        return productRepository.findByConditions(name, category);
    }
    
    @Override
    public List<Product> findAll() {
        return productRepository.findAll();
    }
    
    @Override
    public Class<Product> getEntityClass() {
        return Product.class;
    }
}

// 4. 创建产品导出模板（通过API）
POST /api/template-export/templates
{
  "templateName": "产品基本信息",
  "templateCode": "PRODUCT_BASIC",
  "entityClass": "com.example.excel_export.entity.Product",
  "fields": ["id", "name", "category", "price"],
  "description": "产品基本信息导出模板"
}
```

### 方法二：传统方式（不推荐，但仍可使用）

1. 创建新的实体类
2. 创建对应的Repository接口
3. 创建对应的Service类
4. 在ExportController中添加新的导出方法
5. 创建对应的导出配置

## 注意事项

1. **数据库连接**：确保MySQL服务正在运行且连接配置正确
2. **字段映射**：导出字段名需要与实体类的字段名匹配
3. **大文件导出**：大量数据导出时可能需要调整内存设置
4. **权限控制**：生产环境中建议添加权限验证
5. **日志记录**：建议添加导出操作的日志记录

## 常见问题

### Q: 如何添加新的导出字段？
A: 在导出配置的fields数组中添加字段名，字段名需要与实体类的属性名对应。

### Q: 如何自定义Excel样式？
A: 修改ExcelExportService中的createHeaderStyle和createDataStyle方法。

### Q: 如何支持大数据量导出？
A: 可以考虑分批次查询数据，使用SXSSFWorkbook进行流式导出。

### Q: 如何添加导出权限控制？
A: 在Controller方法上添加Spring Security注解或自定义权限验证。

## 许可证

MIT License