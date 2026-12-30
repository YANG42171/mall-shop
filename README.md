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
