# 数据库初始化说明

## 数据库表结构

本系统包含三个核心数据表：

### 1. admin（管理员表）
- 用于存储系统管理员信息
- 默认账号：admin / admin

### 2. coach（教练表）
- 用于存储驾校教练信息
- 包含教练证号、教学车型等信息
- 示例账号：coach1 / 123456

### 3. student（学员表）
- 用于存储学员信息
- 包含身份证号、报名车型、学习进度等信息
- 示例账号：student1 / 123456

## 导入步骤

### 方法一：使用MySQL命令行
```bash
# 登录MySQL
mysql -u root -p

# 执行SQL文件
source /path/to/springboot/src/main/resources/sql/schema.sql
```

### 方法二：使用Navicat或其他数据库工具
1. 打开Navicat连接到MySQL
2. 点击"运行SQL文件"
3. 选择 `schema.sql` 文件
4. 点击"开始"执行

### 方法三：直接复制SQL语句
1. 打开 `schema.sql` 文件
2. 复制所有SQL语句
3. 在MySQL客户端或Navicat的查询窗口中粘贴并执行

## 默认账号信息

### 管理员
- 用户名：admin
- 密码：admin
- 角色：ADMIN

### 教练
- 用户名：coach1
- 密码：123456
- 角色：COACH

### 学员
- 用户名：student1
- 密码：123456
- 角色：STUDENT

## 注意事项

1. 确保MySQL版本 >= 5.7
2. 数据库名称为：schema
3. 字符集：utf8mb4
4. 执行前请确认application.yml中的数据库配置正确
