# 阅享校园——图书借阅管理系统

## 作者信息

- 姓名：隆雯涛
- 学号：202430452695
- 班级：24网络工程
- 课程：网络应用架构设计与开发
- GitHub：https://github.com/longwt-666/campus-library-system

本项目是与电商网站同构的 B/S 管理系统，完整实现“浏览查询 → 加入暂存 → 提交借阅单 → 通知确认 → 历史查询”主干流程，并提供图书目录、借阅单、读者、统计报表和行为日志管理。

> **在线地址：http://106.52.92.148**（腾讯云轻量应用服务器，广州）
>
> 课程验收账户：管理员 `admin`，读者 `reader`。测试口令见课程实验报告，公开仓库不额外公布管理员口令。服务器有效期至 2027 年 12 月 13 日。

## 实际部署记录

- 2026 年 12 月 13 日部署于腾讯云轻量应用服务器：Ubuntu 24.04 LTS、2 核 2 GB、Docker 29.1.3、Docker Compose 2.40.3、MySQL 8.4、Nginx 1.27。
- 生产环境使用 Spring Boot `prod` 配置，Nginx 监听公网 80 端口并反向代理应用，MySQL 仅在 Docker 内部网络开放。
- 已核验 MySQL 容器健康、Spring Boot 启动成功，以及公网馆藏列表和静态资源可访问。
- 已通过 34 项真实 HTTP 会话与 CSRF 表单验收，覆盖注册登录、检索、暂存、提交、确认、归还、历史、统计、目录管理、读者管理、行为日志和越权拦截。
- 已生成 MySQL 逻辑备份 `/home/ubuntu/library-2026-12-13.sql`，生产数据保存在 Docker 持久化数据卷中。
- QQ 邮箱 SMTP 的启用及真实收件验证结果以最终实验报告为准，不把“未配置邮件”当作发送成功。

## 1. 技术栈

- Java 17、Spring Boot 3.3.5、Spring MVC
- Spring Security：登录、注销、角色权限、BCrypt、CSRF 防护
- Spring Data JPA / Hibernate：实体映射、事务与悲观锁
- Thymeleaf、Bootstrap 5、原生 CSS/JavaScript、ECharts
- MySQL 8：生产数据库
- H2：本地演示与自动化测试数据库
- Docker Compose、Nginx：腾讯云部署

Spring Boot 3 使用 `jakarta.*` 命名空间，项目不依赖 `javax.*`。

## 2. 功能清单

### 读者端

- 注册、登录、注销，账户停用后不能登录
- 图书分页浏览，按书名、作者、ISBN 查询，按分类筛选
- 图书详情、馆藏位置和可借数量展示
- 借阅暂存架添加、数量修改、移除
- 提交借阅单时进行事务处理，锁定图书记录并扣减可借数量
- 查看待确认、借阅中、已归还、已取消和逾期状态
- 待确认阶段可取消借阅，系统恢复馆藏
- 管理员确认后记录邮件通知状态，支持历史借阅查询

### 管理端

- 图书添加、编辑、逻辑删除、上下架和馆藏数量维护
- 借阅单筛选、确认、取消、归还和通知重发
- 归还或取消待确认借阅单时自动恢复馆藏
- 读者列表、账户启停、个人借阅历史和行为日志
- 最近 7 日借阅趋势、分类借阅构成、热门图书和最新借阅单
- 浏览、提交、确认、归还、取消日志查询

## 3. 项目结构

```text
campus-library-system/
├── pom.xml                         # Maven依赖与构建配置
├── Dockerfile                      # 应用镜像构建
├── docker-compose.yml              # MySQL、应用、Nginx编排
├── .env.example                    # 环境变量模板，不含真实口令
├── deploy/nginx.conf               # Nginx反向代理
├── src/main/java/com/longwt/library/
│   ├── config/                     # 安全配置和演示数据初始化
│   ├── controller/                 # HTTP请求、权限边界和页面跳转
│   ├── dto/                        # 注册、图书表单与统计对象
│   ├── entity/                     # 读者、图书、暂存、借阅单、日志实体
│   ├── repository/                 # Spring Data JPA数据访问接口
│   ├── service/                    # 业务规则、事务、邮件与统计
│   └── exception/                  # 业务异常
├── src/main/resources/
│   ├── templates/                  # 读者端和管理端Thymeleaf页面
│   ├── static/                     # 本地CSS、JavaScript和图标
│   ├── application.yml             # 本地默认配置
│   └── application-prod.yml        # MySQL生产配置
└── src/test/                       # 服务、权限与流程测试
```

## 4. 本地运行

### 4.1 环境要求

安装 JDK 17 和 Maven 3.9 或兼容版本。默认使用 H2 文件数据库，不要求本地安装 MySQL；生产环境通过 `prod` 配置使用 MySQL。

### 4.2 设置演示账户

首次启动前设置初始密码。以下为 PowerShell 示例，请把占位文字替换为自己的强密码：

```powershell
$env:APP_ADMIN_PASSWORD="请替换为管理员强密码"
$env:APP_READER_PASSWORD="请替换为读者强密码"
mvn spring-boot:run
```

Linux / macOS：

```bash
export APP_ADMIN_PASSWORD='请替换为管理员强密码'
export APP_READER_PASSWORD='请替换为读者强密码'
mvn spring-boot:run
```

访问 `http://localhost:8080`。首次启动创建 `admin` 和 `reader` 两个演示账户，口令分别为上述环境变量的值；数据库中只保存 BCrypt 哈希。未设置变量时会跳过对应账户初始化并输出警告。

### 4.3 自动化测试

```bash
mvn test
```

测试使用独立 H2 内存数据库，不读取或修改本地 `data/` 中的数据。

## 5. 推送到 GitHub

先在 GitHub 创建空的 Public 仓库 `campus-library-system`，不要同时生成远程 README。然后在项目目录执行：

```bash
git remote add origin https://github.com/longwt-666/campus-library-system.git
git branch -M main
git push -u origin main
```

如果已经执行过 `git remote add origin`，改用 `git remote set-url origin <仓库地址>`。推送时按照 GitHub 提示完成授权，不要把 Personal Access Token 写进代码或命令历史文件。

## 6. 腾讯云部署

### 6.1 购买与安全组

1. 选择腾讯云轻量应用服务器，建议 2 核 4 GB、5 Mbps 左右带宽，购买时长覆盖提交后至少 3 个月。
2. 地域优先选择广州或距离学校较近的地域，镜像选择 Ubuntu 24.04 LTS。
3. 在防火墙中开放 TCP 80；配置域名和证书后再开放 TCP 443。
4. SSH 的 22 端口尽量只允许自己的公网 IP，不要使用弱密码。

### 6.2 安装 Docker

连接服务器后执行：

```bash
sudo apt update
sudo apt install -y docker.io docker-compose-v2 git
sudo systemctl enable --now docker
sudo usermod -aG docker $USER
```

注销并重新连接服务器，再执行 `docker version` 和 `docker compose version` 验证。若 Ubuntu 软件源没有 `docker-compose-v2`，应根据腾讯云当前软件源提示安装兼容的 Docker Compose 插件，而不是盲目执行不兼容命令。

### 6.3 拉取代码并配置密钥

```bash
git clone https://github.com/longwt-666/campus-library-system.git
cd campus-library-system
cp .env.example .env
chmod 600 .env
nano .env
```

至少替换 `DB_PASSWORD`、`MYSQL_ROOT_PASSWORD`、`APP_ADMIN_PASSWORD`、`APP_READER_PASSWORD`。数据库两个密码应不同，管理员与读者测试账户也应使用不同口令。`.env` 已在 `.gitignore` 中，禁止提交。

### 6.4 配置 QQ 邮箱 SMTP

1. 登录 QQ 邮箱网页版，在设置中找到账户与 POP3/SMTP 服务。
2. 按 QQ 邮箱当前页面指引开启服务并生成 SMTP 授权码。
3. 在 `.env` 中设置：

```dotenv
MAIL_ENABLED=true
MAIL_HOST=smtp.qq.com
MAIL_PORT=465
MAIL_SSL=true
MAIL_USERNAME=你的完整QQ邮箱地址
MAIL_PASSWORD=QQ邮箱SMTP授权码
MAIL_FROM=你的完整QQ邮箱地址
```

授权码不是 QQ 密码。若云服务器邮件端口或邮箱服务策略发生变化，应以腾讯云和 QQ 邮箱的实际提示为准；发送失败时借阅单会显示“发送失败”，不会伪装成功。

### 6.5 启动和验证

```bash
docker compose --env-file .env up -d --build
docker compose ps
docker compose logs --tail=100 app
```

看到应用启动成功后，访问 `http://服务器公网IP`，完成以下验证：

1. 读者注册、登录、浏览和查询。
2. 加入暂存架并提交借阅单。
3. 管理员确认借阅，读者邮箱收到通知。
4. 管理员办理归还，读者历史显示“已归还”。
5. 检查统计图表、读者日志以及普通读者访问 `/admin` 时的 403 拦截。

### 6.6 数据备份与更新

备份 MySQL 数据卷：

```bash
docker compose exec db sh -c 'mysqldump -uroot -p"$MYSQL_ROOT_PASSWORD" library' > "library-$(date +%F).sql"
```

更新应用：

```bash
git pull
docker compose --env-file .env up -d --build app
docker compose logs --tail=100 app
```

停止服务不会删除数据卷：

```bash
docker compose down
```

**不要对需要保留数据的环境执行 `docker compose down -v`，因为 `-v` 会删除数据库卷。**

## 7. 安全与实现说明

- 用户密码只以 BCrypt 哈希保存，注册和登录不会把密码写入日志。
- 数据库、邮箱和测试账户口令均由环境变量注入，仓库不包含真实密钥。
- Spring Security 对 `/admin/**` 实施服务端角色鉴权，隐藏按钮不能替代权限检查。
- 写操作要求 CSRF 令牌；JPA 参数绑定避免字符串拼接 SQL。
- 提交借阅单时使用事务和 `PESSIMISTIC_WRITE` 行锁，防止并发超借。
- 图书删除采用逻辑删除，保证历史借阅单仍有完整书目快照。
- 本地未配置 SMTP 时显示“未配置邮件”；生产发送失败显示“发送失败”。
- 借阅期限固定为 30 天，逾期状态根据当前日期动态计算，不额外设计罚款规则。

## 8. AI 使用说明

本项目在需求梳理、分层架构设计、代码草稿、测试用例、页面样式、文档和排错过程中使用 Kimi 辅助。核心代码段在源文件注释中标注。所有功能均通过 Maven 自动化测试和真实浏览器流程验收；浏览器验收中发现的“新增图书可借数量翻倍”问题已修复，并补充回归测试。

AI 输出没有被直接视为正确结果。部署地址、邮件发送结果、Git 提交和截图必须以实际执行结果为准，不由 AI 编造。
