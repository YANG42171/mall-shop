# 数码电商商城（Vue3 + SpringBoot 全栈项目）

> 《Web 框架开发》实验课期末大作业配套源码。商品品类为数码产品，包含游客浏览、注册登录、购物车、下单、个人中心地址管理、后台商品/订单/用户管理等完整闭环。

## 一、技术栈

| 层次 | 技术 |
| --- | --- |
| 前端 | Vue 3.5（`<script setup>` 组合式 API）、Vite 5、Vue Router 4（嵌套/动态路由、懒加载、守卫）、Vuex 4（模块化、getters、actions）、Axios、Element Plus 2.8 |
| 后端 | Spring Boot 3.2、JDK 17、MyBatis、PageHelper、MySQL 8、Sa-Token、BCrypt、Validation、Lombok |
| 部署 | Nginx（history 回退 + `/api` 反向代理）、后端 jar 独立运行 |

## 二、目录结构

```
mall-shop
├─ db/init.sql                 # 数据库脚本（建库建表+索引+测试数据）
├─ 代码
│  ├─ mall-frontend/           # Vue3 前端工程
│  └─ mall-backend/            # Spring Boot 后端工程
├─ deploy/nginx.conf           # Nginx 部署配置示例
└─ README.md
```

## 三、环境要求

- JDK 17（必须，Spring Boot 3.x 不支持 JDK 8）
- Maven 3.9+
- Node.js 18+（推荐 20）
- MySQL 8.0+
- Nginx 1.20+（生产部署可选）

## 四、启动顺序

### 1. 导入数据库
# 数据库说明

- 库名：`mall`
- 字符集：`utf8mb4`
- 存储引擎：InnoDB
- 适用版本：MySQL 8.0+
- 导入方式：`mysql -uroot -p < init.sql`，或 Navicat 运行 `init.sql`

## 表清单（8 张）

| 表名 | 说明 |
| --- | --- |
| sys_user | 用户表，角色 user/admin，密码为 BCrypt 密文 |
| user_address | 收货地址表，支持默认地址 |
| goods_category | 商品分类表 |
| goods | 商品 SPU 表（名称、品牌、副标题、详情、上下架、销量） |
| goods_spec | 商品 SKU 规格表（规格名、价格、库存、SKU 编码） |
| cart | 购物车表（用户 + SKU 唯一） |
| orders | 订单主表（订单号、金额、状态、收货信息快照） |
| order_item | 订单明细表（商品名称/规格/价格快照） |

## 默认账号

- 管理员：`admin` / `123456`
- 普通用户：`user` / `123456`

> 若使用其他 BCrypt 哈希，可在后端启动后通过注册接口重新创建账号；`init.sql` 中哈希对应明文 `123456`。

```sql
-- 用 Navicat 或命令行执行 db/init.sql
mysql -uroot -p < db/init.sql
```

脚本会自动创建 `mall` 数据库、8 张表并写入测试数据。

### 2. 启动后端

修改 `source/mall-backend/src/main/resources/application.yml` 中的数据库账号密码：

```yaml
spring:
  datasource:
    username: root
    password: 
```

然后：

```bash
cd source/mall-backend
mvn spring-boot:run
# 或打包后运行
mvn clean package -DskipTests
java -jar target/mall-backend.jar
```

后端地址：`http://localhost:8080`

### 3. 启动前端

```bash
cd source/mall-frontend
npm install
npm run dev
```

浏览器访问：`http://localhost:5173`

开发环境通过 `vite.config.js` 把 `/api` 代理到 `http://localhost:8080` 并去掉 `/api` 前缀，无跨域问题。

### 4. 生产部署（Nginx）

```bash
cd source/mall-frontend
npm run build        # 生成 dist/
```

将 `dist` 内容放到 Nginx 的 html 目录，使用 `deploy/nginx.conf` 配置（history 模式 `try_files` 回退，`/api` 反向代理到 8080），`nginx -s reload` 生效。

## 五、默认测试账号

| 角色 | 用户名 | 密码 |
| --- | --- | --- |
| 管理员 | admin | 123456 |
| 普通用户 | user | 123456 |

也可以在登录页自行注册，新用户角色默认为 `user`。

## 六、接口清单（统一前缀，开发环境为 `/api`，代理后转发到后端根路径）

### 用户与地址
- `POST /user/register` 注册（用户名唯一校验 + BCrypt 加密）
- `POST /user/login` 登录（签发 Sa-Token）
- `GET  /user/info` 当前用户信息
- `PUT  /user/update` 修改个人信息
- `GET  /address/list` 地址列表
- `POST /address/save` 新增/编辑地址
- `DELETE /address/{id}` 删除地址
- `PUT  /address/default/{id}` 设置默认地址

### 商品（游客可访问）
- `GET /goods/list` 商品分页（name/categoryId/brand 组合筛选）
- `GET /goods/category` 分类列表
- `GET /goods/{id}` 商品详情（含 SKU 规格库存）

### 购物车（需登录）
- `GET /cart/list`
- `POST /cart/add`
- `PUT /cart/update/num?id=&num=`
- `PUT /cart/update/check?id=&checked=`
- `PUT /cart/checkAll?checked=`
- `DELETE /cart/{id}`

### 订单（需登录）
- `POST /order/create` 提交订单（事务扣库存 + 明细快照 + 清购物车）
- `GET /order/list` 我的订单
- `GET /order/{id}` 订单详情

### 后台管理（需 admin 角色）
- `GET /admin/goods/list`、`POST /admin/goods/save`、`PUT /admin/goods/status`、`DELETE /admin/goods/{id}`
- `GET /admin/order/list`、`PUT /admin/order/status`
- `GET /admin/user/list`

统一返回体：

```json
{ "code": 200, "message": "操作成功", "data": {}, "timestamp": 1766000000000 }
```

## 七、核心设计说明

1. **权限控制**：前端路由 `meta.requiresAuth / requiresAdmin` + 全局前置守卫；后端 Sa-Token 登录拦截器 + `@SaCheckRole("admin")`，前后端双重校验，不仅靠隐藏按钮。
2. **请求层**：Axios 实例统一 `baseURL`、超时、请求头注入 `Authorization: Bearer <token>`，响应拦截器统一处理 401/403/500 与业务错误码，错误提示节流、Loading 计数统一控制。
3. **Vuex 模块化**：`user / goods / cart / order` 四个命名空间模块；购物车合计金额、勾选数量、全选状态由 getters 计算。
4. **下单事务**：`@Transactional` 内执行 `UPDATE goods_spec SET stock=stock-#{num} WHERE id=#{specId} AND stock>=#{num}` 条件扣减，影响行数为 0 即库存不足并回滚；订单明细保存商品名称、规格、价格快照。
5. **数据库**：8 张表（用户、地址、分类、商品 SPU、规格 SKU、购物车、订单、订单明细），含索引、字段注释和测试数据。

## 八、常见问题

1. **启动报数据库连接失败**：检查 MySQL 是否启动、`application.yml` 账号密码是否正确、是否已执行 `init.sql`。
2. **登录提示 401**：确认后端 8080 已启动；前端代理目标端口与后端一致。
3. **刷新页面 404**：开发环境由 Vite 处理；生产环境必须配置 Nginx `try_files $uri $uri/ /index.html`。
4. **图片不显示**：测试数据使用在线占位图 `picsum.photos`，需联网；可将 `main_image` 替换为本地图片路径。
5. **JDK 版本错误**：Spring Boot 3.x 必须使用 JDK 17 及以上。

## 九、Git 与提交

建议初始化 Git 仓库，`.gitignore` 已忽略 `node_modules/`、`target/`、`dist/`、IDE 文件。提交时请勿上传依赖与构建产物。

```bash
git init
git add .
git commit -m "feat: 数码电商商城全栈项目"
```

> 源码仓库地址（Gitee/GitHub 地址）：https://github.com/YANG42171/mall-shop