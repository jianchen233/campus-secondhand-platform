# 校园二手交易平台

面向高校学生的 C2C 闲置物品交易系统，采用 Spring Boot + MyBatis-Plus + MySQL + Vue 3 前后端分离架构，并整合在同一个 IntelliJ IDEA 工程中。

## 技术栈

- 后端：Spring Boot 3.2.5、Spring MVC、MyBatis-Plus 3.5.7、JWT、BCrypt
- 数据库：MySQL 8.0
- 前端：Vue 3、Vite、Vue Router、Pinia、Axios、Element Plus
- 开发工具：JDK 17、Maven、Node.js 18+、IntelliJ IDEA

## 功能模块

### 买家

- 注册登录、浏览和搜索商品
- 商品详情、收藏、购物车
- 卖家沟通、商品评价留言
- 创建订单、模拟支付、确认收货
- 订单完成后的信用评价、纠纷申请

### 卖家

- 个人资料和头像维护
- 商品发布、图片上传、编辑、上下架
- 销售订单处理、发货
- 销售收入、订单完成率、信用评分统计

### 管理员

- 用户启用、封禁和审核
- 商品审核、违规下架
- 分类、订单纠纷、评价、公告管理
- 最近 7/30 天新增用户、订单和成交趋势

## 项目结构

```text
CampusSecondhandPlatform/
├─ src/main/java/                 Spring Boot 后端源码
├─ src/main/resources/            后端配置和自动升级脚本
├─ database/
│  ├─ campus_secondhand.sql       原始业务表结构和初始化数据
│  ├─ feature_upgrade.sql        统计视图、扩展字段和索引
│  └─ goods_review_upgrade.sql   商品评价留言表
├─ frontend/                      Vue 3 前端
└─ pom.xml
```

## 本地启动

### 1. 准备数据库

在 MySQL 中创建数据库 `test`，字符集选择 `utf8mb4`，然后依次在 Navicat 中执行：

1. `database/campus_secondhand.sql`
2. `database/feature_upgrade.sql`
3. 启动后端后，`t_goods_review`、`t_favorite` 和 `t_announcement` 会由自动升级脚本创建；也可以手工执行 `database/goods_review_upgrade.sql`

### 2. 配置数据库连接

复制配置文件：

```text
src/main/resources/application.properties.example
```

另存为：

```text
src/main/resources/application.properties
```

把数据库密码改为本机 MySQL 密码。项目默认使用：

```text
数据库：test
用户名：root
端口：3306
```

### 3. 启动后端

在 IDEA 中运行 `org.example.test_fin.TestFinApplication`，或执行：

```powershell
mvnw.cmd spring-boot:run
```

启动成功后地址为 `http://127.0.0.1:8080`。

### 4. 启动前端

```powershell
cd frontend
npm install
npm run dev
```

浏览器访问 `http://localhost:5173`。

## 初始化测试账号

| 角色 | 用户名 | 密码 | 说明 |
|---|---|---|---|
| 管理员 | `admin` | `123456` | 后台管理 |
| 卖家 | `seller02` | `123456` | 发布与销售 |
| 买家 | `buyer01` | `123456` | 下单与评价 |

部分原始账号可能已被数据库初始化脚本调整，请以实际数据库中的用户名为准。

## 图片说明

运行后上传的图片保存在后端项目根目录的 `uploads/goods/`。数据库保存相对地址，例如：

```text
/uploads/goods/example.jpg
```

`uploads/` 默认不提交到 Git。如果需要把演示图片一起提交，可在确认图片无敏感信息后执行：

```powershell
git add -f uploads/goods/*
```

## 安全说明

- 用户密码使用 BCrypt 加密存储。
- 后端接口使用 JWT 进行认证，并对管理员和卖家操作进行角色校验。
- `application.properties` 已从 Git 忽略，真实数据库密码不会上传。
- 上传文件只允许常见图片格式，并限制单张大小为 5 MB。