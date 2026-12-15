# SmallBiz Manager

**免费开源的中小商户进销存系统**：商品、库存、采购、销售、客户、供应商、赊账、报表，手机和电脑都能用。

全部功能免费，不限商品数量，没有会员，也不需要激活码。数据保存在你自己的电脑或服务器上。

*Free, open-source inventory and sales management for small shops. Every feature is unlocked. Self-hosted, with Chinese and English UI. MIT licensed.*

![仪表盘截图](docs/images/dashboard.png)

## 功能

- **商品与库存**：分类、图片、扫码录入、打印条码标签、低库存提醒、盘点、库存流水
- **多仓库**：分仓记录库存，仓库之间调拨
- **采购**：供应商、采购单、收货入库，自动按加权平均更新成本
- **销售**：开单、批发价、客户协议价、整单优惠、打印销售单
- **赊账**：应收账款、收款登记、账龄、对账单
- **员工账号**：店员和管理员两种角色，店员看不到成本和利润
- **报表**：销售趋势、商品和客户排行、毛利
- **Excel 导入导出**
- **多店铺**：一个账号管理多家店，数据互相隔离
- 中文 / 英文界面，支持 7 种货币，可以安装到手机桌面

## 用 Docker 运行（推荐）

需要先安装 [Docker](https://docs.docker.com/get-docker/)（Windows 和 Mac 装 Docker Desktop）。建议至少 2GB 内存。

```bash
git clone https://github.com/bc253181-coder/smallbiz-manager.git
cd smallbiz-manager/deploy
cp .env.example .env
```

用文本编辑器打开 `deploy/.env`，填好必填项：

| 变量 | 只在自己电脑上用 | 放到公网服务器 |
|---|---|---|
| `DOMAIN` | `http://localhost` | 你的域名，例如 `shop.example.com` |
| `COOKIE_SECURE` | `false` | `true` |
| `MYSQL_ROOT_PASSWORD`、`DB_PASSWORD` | 两个不同的随机密码 | 同左 |
| `JWT_SECRET` | 至少 32 个字符的随机字符串 | 同左 |

然后启动：

```bash
docker compose up -d --build
```

第一次构建需要几分钟。完成后打开 `http://localhost`（或你的域名），注册账号就能用。

公网部署的要求、备份和恢复、升级步骤见 [docs/05-deployment.md](docs/05-deployment.md)。**请定期备份**，数据只保存在你自己的机器上。

## 本地开发

技术栈：Spring Boot 4.1 · Java 25 · MySQL 8.4 · Flyway · JWT；React 19 · TypeScript · Vite · Tailwind CSS 4 · TanStack Query。

**前置条件**：JDK 25、Node.js 22+、MySQL 8.4（已创建 `smallbiz` 与 `smallbiz_test` 库）。
复制 `.env.example` 为 `.env.dev`，填写数据库账号和 `JWT_SECRET`。

```bash
# 后端（http://localhost:8080）
cd backend
./mvnw spring-boot:run      # Windows: mvnw.cmd spring-boot:run
```

```bash
# 前端（http://localhost:5173，/api 自动转发到后端）
cd frontend
npm install
npm run dev
```

### 测试

```bash
cd backend
./mvnw test                 # 使用 smallbiz_test 库，每次运行前自动清空重建
```

```bash
cd frontend
npm run build               # 多语言检查 + 类型检查 + 生产构建
npm run lint
```

端到端测试（Playwright，使用系统自带的 Edge）覆盖的是收费模式，运行前要用 `BILLING_ENABLED=true` 启动后端：

```bash
cd e2e
npm install
npm test
```

e2e 会读取 `.env.dev` 中的 `DEV_TEST_EMAIL` / `DEV_TEST_PASSWORD`（需在 `PLATFORM_ADMIN_EMAILS` 中）；每次运行会在开发库中新建测试账号和店铺（邮箱以 `@e2e.test` 结尾）。

## 可选功能

- **AI 客服**：填写 `ANTHROPIC_API_KEY` 后启用，费用由你自己的 API 账号承担。不填时客服用内置话术回答
- **收费运营**：项目保留了会员、激活码和付款功能，默认关闭。想自己运营收费站点时设置 `BILLING_ENABLED=true`，见 [docs/16](docs/16-lifetime-membership.md)、[docs/17](docs/17-code-dispenser.md)、[docs/18](docs/18-quick-code.md)

## 文档

设计文档和开发记录在 [docs/](docs/)。其中关于会员和价格的内容写于收费时期，现在只适用于 `BILLING_ENABLED=true`。

## 许可证

[MIT](LICENSE)：可以自由使用、修改和商用，保留版权声明即可。软件按“现状”提供，不附带担保。
