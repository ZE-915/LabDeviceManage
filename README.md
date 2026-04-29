# 实验室设备借用管理系统 v3.0

## 项目简介

本系统是一个基于 Spring Boot 的实验室设备借用管理系统，提供设备浏览、借用申请、审批流程、借用历史查询、超时违规管理等功能。系统分为普通用户和管理员两种角色，支持完整的借用申请→审批→借出→归还工作流，并具备超时自动检测与违规记录管理功能。

## 技术栈

| 技术 | 版本 | 说明 |
|------|------|------|
| Spring Boot | 2.7.18 | 核心框架 |
| MyBatis | 2.2.2 | 数据访问层 |
| Thymeleaf | 默认 | 模板引擎 |
| MySQL | 5.7+ | 数据库 |
| Maven | 3.6+ | 项目构建 |
| JDK | 1.8 | Java 运行环境 |

## v3.0 新增功能

### 1. 超时自动检测模块

- 定时任务每天凌晨1:00自动检测所有状态为borrowed的借用记录
- 自动识别超时未归还设备并创建违规记录
- 同一借用记录不重复创建违规记录（通过borrow_record_id唯一约束保障）

### 2. 违规记录管理模块

**管理员功能：**
- 查看所有违规记录列表（分页）
- 按用户/设备/状态筛选违规记录
- 查看违规详情（关联借用记录信息、当前实时超时天数）
- 处理违规（填写处理备注，记录处理人ID和处理时间）
- 违规统计：各用户违规次数排行、设备被超时次数排行
- 设备使用率统计：查询指定设备在某时间段内的借用天数占比

**用户功能：**
- 查看自己的违规记录列表
- 查看违规次数统计（总次数、未处理、已处理）
- 查看违规详情

### 3. 权限影响模块

- 有未处理(untreated)违规记录的用户禁止发起新的借用申请
- 违规记录处理(processed)后恢复正常借用权限
- 申请时实时校验并给出明确提示

### 4. 归还违规联动（采用方案B）

- 管理员确认归还时自动检测是否超时
- 超时归还自动创建或更新违规记录
- 保证归还完成后设备状态正确变为available

### 5. 违规通知与提醒

- 用户登录后，若有未处理违规记录，页面顶部显示警告提示
- 首页看板显示未处理违规数和超时未还设备数

## 项目结构（v3.0新增/修改部分）

```
lab/
├── 创建表.sql                          # 新增violation表及测试数据
├── src/main/java/org/example/lab/
│   ├── LabApplication.java             # 新增@EnableScheduling注解
│   ├── controller/
│   │   ├── ViolationController.java    # 【新增】违规管理控制器
│   │   ├── BorrowController.java       # 【修改】详情页添加违规数据
│   │   └── IndexController.java        # 【修改】首页添加违规看板数据
│   ├── entity/
│   │   └── Violation.java              # 【新增】违规记录实体类
│   ├── mapper/
│   │   ├── ViolationMapper.java        # 【新增】违规记录Mapper
│   │   └── BorrowApplyMapper.java      # 【修改】新增设备使用率查询
│   ├── service/
│   │   ├── ViolationService.java       # 【新增】违规服务接口
│   │   └── impl/
│   │       ├── ViolationServiceImpl.java  # 【新增】违规服务实现
│   │       └── BorrowApplyServiceImpl.java # 【修改】集成违规校验和联动
│   └── task/
│       └── TimeoutCheckTask.java       # 【新增】超时检测定时任务
├── src/main/resources/
│   ├── mapper/
│   │   ├── ViolationMapper.xml         # 【新增】违规记录SQL映射
│   │   └── BorrowApplyMapper.xml       # 【修改】新增设备使用率SQL
│   └── templates/
│       ├── index.html                  # 【修改】添加违规提示和看板
│       ├── violation/
│       │   ├── my.html                 # 【新增】我的违规记录页面
│       │   └── detail.html             # 【新增】违规详情页面
│       ├── admin/
│       │   ├── violation-list.html     # 【新增】违规记录管理页面
│       │   ├── violation-stats.html    # 【新增】违规统计页面
│       │   ├── device-usage.html       # 【新增】设备使用率统计页面
│       │   └── *.html                  # 【修改】所有admin页面添加"我的违规"导航
│       └── borrow/detail.html          # 【修改】显示关联违规信息
└── 设计文档.md                          # 【修改】更新为v3.0设计文档
```

## 数据库配置

数据库名：`equipment`，端口：`3308`，用户名/密码：`root/root`

### violation 违规记录表（v3.0新增）

| 字段 | 类型 | 说明 |
|------|------|------|
| violation_id | INT | 主键自增 |
| user_id | INT | 违规用户ID，外键 |
| device_id | INT | 违规设备ID，外键 |
| borrow_record_id | INT | 关联借用记录ID，外键，唯一约束 |
| violation_start_date | DATE | 违规开始日期（计划归还日期次日） |
| violation_days | INT | 违规天数（首次检测时的快照值） |
| status | VARCHAR(20) | 状态：untreated/processed |
| process_date | DATETIME | 处理时间 |
| process_user_id | INT | 处理人ID，外键 |
| process_note | VARCHAR(500) | 处理备注 |

## 快速开始

### 环境准备

1. JDK 1.8
2. MySQL 5.7+
3. Maven 3.6+

### 安装步骤

1. 创建数据库并导入表结构：

```sql
CREATE DATABASE IF NOT EXISTS equipment DEFAULT CHARSET utf8mb4;
USE equipment;
-- 执行 创建表.sql 中的建表语句
```

2. 修改 `src/main/resources/application.yml` 中的数据库连接信息（如有不同）

3. 编译项目：

```bash
mvn compile
```

4. 运行项目：

```bash
mvn spring-boot:run
```

5. 访问系统：浏览器打开 `http://localhost:8080`

### 默认账号

系统启动后需自行注册账号，注册时选择角色（管理员/普通用户）。

## 功能说明

### 普通用户功能

- 浏览设备列表，查看设备详情
- 提交借用申请（有未处理违规时禁止申请）
- 查看我的借用申请列表
- 取消待审核的申请
- 查看借用历史
- 查看我的违规记录和统计
- 个人资料管理

### 管理员功能

- 包含普通用户所有功能
- 用户管理（查看、编辑、禁用、删除）
- 设备管理（增删改查）
- 分类管理（增删改查）
- 借用审批（批准/驳回）
- 确认借出/确认归还
- 查看全部借用记录
- 违规记录管理（列表、筛选、详情、处理）
- 违规统计（用户排行、设备排行）
- 设备使用率统计
- 工作台统计（待审批数、借出中数、今日新增数、设备总数、未处理违规数、超时未还数）

### 借用申请状态流转

```
待审核(pending) → 已批准(approved) → 借用中(borrowed) → 已归还(returned)
     ↓                  ↓
已取消(cancelled)    已驳回(rejected)
```

### 违规记录状态流转

```
未处理(untreated) → 已处理(processed)
```

## 业务联动规则说明

本项目采用**方案B**：允许直接归还，归还后自动处理违规记录。

**选择原因：**
1. 提高管理员操作效率，无需强制先处理违规再归还
2. 设备归还是更紧急的操作，不应被违规处理流程阻塞
3. 系统自动更新违规天数为实际超时天数，数据更准确
4. 违规记录保留，用户仍需联系管理员完成最终处理

## 注意事项

1. **密码加密**：密码使用MD5加密存储
2. **Session管理**：登录后使用Session存储用户信息
3. **违规权限校验**：有未处理违规记录时禁止提交新借用申请
4. **超时自动检测**：定时任务每天凌晨1:00执行
5. **违规天数**：violation_days存快照值，页面展示实时计算当前超时天数
6. **事务管理**：归还+违规更新在同一事务中保证数据一致性
