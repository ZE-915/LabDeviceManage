# 实验室设备借用管理系统 v2.0

## 项目简介

本系统是一个基于 Spring Boot 的实验室设备借用管理系统，提供设备浏览、借用申请、审批流程、借用历史查询等功能。系统分为普通用户和管理员两种角色，支持完整的借用申请→审批→借出→归还工作流。

## 技术栈

| 技术 | 版本 | 说明 |
|------|------|------|
| Spring Boot | 2.7.18 | 核心框架 |
| MyBatis | 2.2.2 | 数据访问层 |
| Thymeleaf | 默认 | 模板引擎 |
| MySQL | 5.7+ | 数据库 |
| Maven | 3.6+ | 项目构建 |
| JDK | 1.8 | Java 运行环境 |

## 项目结构

```
lab/
├── pom.xml
├── src/main/java/org/example/lab/
│   ├── LabApplication.java              # 启动类
│   ├── common/
│   │   ├── Result.java                  # 统一返回格式
│   │   └── PageBean.java                # 分页封装
│   ├── config/
│   │   └── WebConfig.java               # Web配置（拦截器注册）
│   ├── controller/
│   │   ├── IndexController.java         # 首页/借用历史
│   │   ├── UserController.java          # 用户登录/注册/个人资料
│   │   ├── DeviceController.java        # 设备浏览
│   │   ├── CategoryController.java      # 分类管理
│   │   └── BorrowController.java        # 借用申请/审批
│   ├── entity/
│   │   ├── User.java                    # 用户实体
│   │   ├── Device.java                  # 设备实体
│   │   ├── Category.java                # 分类实体
│   │   └── BorrowApply.java             # 借用申请实体
│   ├── exception/
│   │   ├── BizException.java            # 业务异常
│   │   └── GlobalExceptionHandler.java  # 全局异常处理
│   ├── interceptor/
│   │   └── LoginInterceptor.java        # 登录拦截器
│   ├── mapper/
│   │   ├── UserMapper.java
│   │   ├── DeviceMapper.java
│   │   ├── CategoryMapper.java
│   │   └── BorrowApplyMapper.java
│   └── service/
│       ├── UserService.java
│       ├── DeviceService.java
│       ├── CategoryService.java
│       ├── BorrowApplyService.java
│       └── impl/                        # 实现类
├── src/main/resources/
│   ├── application.yml                  # 配置文件
│   ├── mapper/*.xml                     # MyBatis映射文件
│   ├── static/
│   │   ├── css/style.css
│   │   └── js/common.js
│   └── templates/
│       ├── index.html                   # 首页
│       ├── login.html                   # 登录页
│       ├── register.html                # 注册页
│       ├── devices.html                 # 设备列表
│       ├── borrow/
│       │   ├── apply.html               # 借用申请
│       │   ├── my.html                  # 我的借用
│       │   ├── detail.html              # 申请详情
│       │   └── history.html             # 借用历史
│       ├── user/
│       │   └── profile.html             # 个人资料
│       └── admin/
│           ├── users.html               # 用户管理
│           ├── devices.html             # 设备管理
│           ├── device-add.html          # 添加设备
│           ├── category.html            # 分类管理
│           ├── borrow-pending.html      # 待审批列表
│           └── borrow-all.html          # 全部借用记录
```

## 数据库配置

数据库名：`equipment`，端口：`3308`，用户名/密码：`root/root`

建表 SQL 见项目根目录的 `创建表.sql` 文件，包含以下表：

| 表名 | 说明 |
|------|------|
| user | 用户表（v1.0 复用） |
| device | 设备表（v1.0 复用） |
| category | 分类表（v1.0 复用） |
| borrow_apply | 借用申请表（v2.0 新增） |

### borrow_apply 表结构（v2.0新增）

| 字段 | 类型 | 说明 |
|------|------|------|
| apply_id | INT | 主键自增 |
| user_id | INT | 申请人ID，外键 |
| device_id | INT | 设备ID，外键 |
| apply_date | DATETIME | 申请时间，系统自动记录 |
| start_date | DATE | 计划借用开始日期 |
| end_date | DATE | 计划归还日期 |
| borrow_days | INT | 借用天数（计算列，数据库自动计算） |
| purpose_type | VARCHAR(20) | 用途类型：course/research/competition/other |
| purpose_note | VARCHAR(500) | 用途说明（other时必填） |
| status | VARCHAR(20) | 状态：pending/approved/rejected/borrowed/returned/cancelled |
| audit_user_id | INT | 审批人ID |
| audit_time | DATETIME | 审批时间 |
| audit_note | VARCHAR(500) | 审批备注（驳回时必填） |
| actual_borrow_time | DATETIME | 实际借出时间 |
| actual_return_time | DATETIME | 实际归还时间 |
| return_note | VARCHAR(500) | 归还备注（必填） |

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
- 提交借用申请（选择设备、时间段、用途类型和说明）
- 查看我的借用申请列表
- 取消待审核的申请
- 查看借用历史
- 个人资料管理

### 管理员功能

- 包含普通用户所有功能
- 用户管理（查看、删除）
- 设备管理（增删改查）
- 分类管理（增删改查）
- 借用审批（批准/驳回）
- 确认借出/确认归还
- 查看全部借用记录
- 工作台统计（待审批数、借出中数、今日新增数、设备总数）

### 借用申请状态流转

```
待审核(pending) → 已批准(approved) → 借用中(borrowed) → 已归还(returned)
     ↓                  ↓
已取消(cancelled)    已驳回(rejected)
```

### 时间冲突检测

系统在以下两个环节进行时间冲突检测：

1. **申请时**：检测同一设备在所选时间段内是否已有状态为 pending/approved/borrowed 的申请
2. **审批时**：再次检测同一设备在所选时间段内是否已有状态为 approved/borrowed 的申请

冲突判断条件：`start_date < 已有申请的end_date AND end_date > 已有申请的start_date`

### borrow_days 数据库计算

借用天数由数据库计算列自动计算：`DATEDIFF(end_date, start_date)`，插入时无需指定。

### 审批日志记录

所有审批操作（批准、驳回、确认借出、确认归还）均通过控制台日志记录，包含：
- 申请ID
- 审批人ID
- 操作时间
- 操作结果
- 相关备注（驳回原因/归还备注）
