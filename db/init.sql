-- ============================================================
-- 数码电商商城 init.sql
-- 库名：mall    字符集：utf8mb4    适用：MySQL 8.0+
-- 默认账号：admin / 123456（管理员）；user / 123456（普通用户）
-- ============================================================
DROP DATABASE IF EXISTS mall;
CREATE DATABASE mall DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE mall;

-- 1. 用户表
CREATE TABLE sys_user (
  id          BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
  username    VARCHAR(50)  NOT NULL COMMENT '登录用户名',
  password    VARCHAR(100) NOT NULL COMMENT 'BCrypt加密密码',
  nickname    VARCHAR(50)  DEFAULT NULL COMMENT '昵称',
  phone       VARCHAR(20)  DEFAULT NULL COMMENT '手机号',
  role        VARCHAR(20)  NOT NULL DEFAULT 'user' COMMENT '角色：user普通用户 admin管理员',
  avatar      VARCHAR(255) DEFAULT NULL COMMENT '头像URL',
  create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
  UNIQUE KEY uk_username (username),
  KEY idx_role (role)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 2. 收货地址表
CREATE TABLE user_address (
  id          BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '地址ID',
  user_id     BIGINT NOT NULL COMMENT '所属用户ID',
  receiver    VARCHAR(50) NOT NULL COMMENT '收货人',
  phone       VARCHAR(20) NOT NULL COMMENT '联系电话',
  province    VARCHAR(50) DEFAULT NULL COMMENT '省',
  city        VARCHAR(50) DEFAULT NULL COMMENT '市',
  district    VARCHAR(50) DEFAULT NULL COMMENT '区/县',
  detail      VARCHAR(200) NOT NULL COMMENT '详细地址',
  is_default  TINYINT NOT NULL DEFAULT 0 COMMENT '是否默认：1是 0否',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收货地址表';

-- 3. 商品分类表
CREATE TABLE goods_category (
  id    BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '分类ID',
  name  VARCHAR(50) NOT NULL COMMENT '分类名称',
  sort  INT NOT NULL DEFAULT 0 COMMENT '排序值，越小越靠前',
  icon  VARCHAR(255) DEFAULT NULL COMMENT '分类图标'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品分类表';

-- 4. 商品SPU表
CREATE TABLE goods (
  id          BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '商品ID',
  category_id BIGINT NOT NULL COMMENT '分类ID',
  goods_name  VARCHAR(100) NOT NULL COMMENT '商品名称',
  brand       VARCHAR(50)  DEFAULT NULL COMMENT '品牌',
  subtitle    VARCHAR(255) DEFAULT NULL COMMENT '副标题/卖点',
  main_image  VARCHAR(255) DEFAULT NULL COMMENT '主图URL',
  detail      TEXT COMMENT '商品详情（富文本/文字）',
  status      TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1上架 0下架',
  sales       INT NOT NULL DEFAULT 0 COMMENT '销量',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_category (category_id),
  KEY idx_status (status),
  KEY idx_name (goods_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品SPU表';

-- 5. 商品SKU规格表（库存与价格落在SKU）
CREATE TABLE goods_spec (
  id        BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '规格ID',
  goods_id  BIGINT NOT NULL COMMENT '所属商品ID',
  spec_name VARCHAR(100) NOT NULL COMMENT '规格名称，如 12+256G 黑色',
  price     DECIMAL(10,2) NOT NULL COMMENT '规格价格',
  stock     INT NOT NULL DEFAULT 0 COMMENT '库存',
  sku_code  VARCHAR(64) DEFAULT NULL COMMENT 'SKU编码',
  UNIQUE KEY uk_sku (sku_code),
  KEY idx_goods (goods_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品SKU规格库存表';

-- 6. 购物车表
CREATE TABLE cart (
  id          BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '购物车ID',
  user_id     BIGINT NOT NULL COMMENT '用户ID',
  spec_id     BIGINT NOT NULL COMMENT 'SKU规格ID',
  num         INT NOT NULL DEFAULT 1 COMMENT '数量',
  checked     TINYINT NOT NULL DEFAULT 1 COMMENT '是否勾选：1是 0否',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_user_spec (user_id, spec_id),
  KEY idx_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='购物车表';

-- 7. 订单主表
CREATE TABLE orders (
  id           BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '订单ID',
  order_no     VARCHAR(32) NOT NULL COMMENT '订单编号',
  user_id      BIGINT NOT NULL COMMENT '下单用户ID',
  total_amount DECIMAL(10,2) NOT NULL COMMENT '订单总金额',
  status       TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0待付款 1已付款 2已发货 3已完成 4已取消',
  receiver     VARCHAR(50) NOT NULL COMMENT '收货人快照',
  phone        VARCHAR(20) NOT NULL COMMENT '收货电话快照',
  address      VARCHAR(300) NOT NULL COMMENT '收货地址快照',
  remark       VARCHAR(255) DEFAULT NULL COMMENT '订单备注',
  create_time  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '下单时间',
  pay_time     DATETIME DEFAULT NULL COMMENT '支付时间',
  UNIQUE KEY uk_order_no (order_no),
  KEY idx_user_status (user_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单主表';

-- 8. 订单明细表（商品快照）
CREATE TABLE order_item (
  id          BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '明细ID',
  order_id    BIGINT NOT NULL COMMENT '订单ID',
  goods_id    BIGINT NOT NULL COMMENT '商品ID',
  spec_id     BIGINT NOT NULL COMMENT 'SKU ID',
  goods_name  VARCHAR(100) NOT NULL COMMENT '商品名称快照',
  spec_name   VARCHAR(100) DEFAULT NULL COMMENT '规格名称快照',
  main_image  VARCHAR(255) DEFAULT NULL COMMENT '商品图片快照',
  price       DECIMAL(10,2) NOT NULL COMMENT '下单单价快照',
  num         INT NOT NULL COMMENT '购买数量',
  KEY idx_order (order_id),
  KEY idx_goods (goods_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单明细表';

-- ===================== 测试数据 =====================
-- 密码均为 123456 的 BCrypt 值
INSERT INTO sys_user (username,password,nickname,phone,role) VALUES
('admin','$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2','系统管理员','13800000000','admin'),
('user','$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2','测试用户','13900000000','user');

INSERT INTO user_address (user_id,receiver,phone,province,city,district,detail,is_default) VALUES
(2,'张三','13900000000','江苏省','镇江市','京口区','学府路1号江苏大学',1),
(2,'张三（公司）','13900000000','江苏省','南京市','栖霞区','仙林大学城文苑路9号',0);

INSERT INTO goods_category (name,sort) VALUES
('手机数码',1),('电脑办公',2),('平板设备',3),('智能配件',4);

INSERT INTO goods (category_id,goods_name,brand,subtitle,main_image,detail,status,sales) VALUES
(1,'星耀 Pro 5G 智能手机','星耀','骁龙旗舰芯片 | 1.5K护眼屏 | 1亿像素','/images/goods/phone1.jpg','星耀Pro搭载旗舰处理器，配备6.78英寸1.5K OLED护眼屏，5000mAh大电池与120W快充，支持全网通5G。',1,328),
(1,'极光 Air 拍照手机','极光','轻薄机身 | 人像影像 | 长续航','/images/goods/phone2.jpg','极光Air主打轻薄手感与人像摄影，后置5000万像素三摄，适合日常记录与拍摄。',1,216),
(2,'锐影 14 轻薄笔记本','锐影','14英寸2.8K屏 | 酷睿Ultra | 16G+1T','/images/goods/laptop1.jpg','锐影14面向学生与办公人群，金属机身约1.3kg，续航长达12小时，预装正版Office。',1,156),
(2,'锋行 16 游戏本','锋行','酷睿i7 | RTX独显 | 240Hz电竞屏','/images/goods/laptop2.jpg','锋行16搭载高性能处理器与独立显卡，散热系统升级，适合3A游戏与视频剪辑。',1,89),
(3,'绘彩 Pad 11 平板电脑','绘彩','11英寸高刷 | 手写笔 | 长续航','/images/goods/pad1.jpg','绘彩Pad 11支持手写笔与键盘，适合网课、笔记、手绘与影音娱乐。',1,245),
(4,'静噪 Pro 无线降噪耳机','声阔','主动降噪 | 40小时续航 | 蓝牙5.3','/images/goods/earphone1.jpg','静噪Pro支持深度主动降噪与通透模式，佩戴舒适，通话清晰。',1,512),
(4,'畅充 65W 氮化镓充电器','极充','三口同充 | 折叠插脚 | 小巧便携','/images/goods/charger1.jpg','65W氮化镓充电器支持手机、平板、笔记本快充，兼容PD/QC协议。',1,688),
(1,'星耀 青春版 手机','星耀','学生优选 | 大电池 | 流畅运行','/images/goods/phone3.jpg','星耀青春版定位千元续航机型，适合日常社交、网课与影音。',0,43);

INSERT INTO goods_spec (goods_id,spec_name,price,stock,sku_code) VALUES
(1,'12GB+256GB 曜石黑',3999.00,200,'SKU-PHONE1-BK-256'),
(1,'12GB+512GB 星河蓝',4499.00,120,'SKU-PHONE1-BL-512'),
(1,'16GB+1TB 晨曦金',4999.00,60,'SKU-PHONE1-GD-1T'),
(2,'8GB+256GB 月光白',2499.00,180,'SKU-PHONE2-WH-256'),
(2,'12GB+512GB 星云灰',2899.00,90,'SKU-PHONE2-GY-512'),
(3,'16GB+512GB 灰色',5999.00,70,'SKU-LAPTOP1-GY-512'),
(3,'32GB+1TB 银色',6999.00,35,'SKU-LAPTOP1-SV-1T'),
(4,'16GB+1TB 黑色',8499.00,40,'SKU-LAPTOP2-BK-1T'),
(5,'8GB+128GB WiFi版',2299.00,160,'SKU-PAD1-128'),
(5,'8GB+256GB 全网通版',2799.00,100,'SKU-PAD1-256-4G'),
(6,'曜石黑 标准版',599.00,300,'SKU-EP-BK'),
(6,'云雾白 标准版',599.00,260,'SKU-EP-WH'),
(7,'65W 三口快充 白色',129.00,500,'SKU-CHARGER-WH');

INSERT INTO cart (user_id,spec_id,num,checked) VALUES
(2,1,1,1),(2,11,2,1);

INSERT INTO orders (order_no,user_id,total_amount,status,receiver,phone,address,remark,pay_time) VALUES
('M20261220101500001',2,4597.00,3,'张三','13900000000','江苏省镇江市京口区学府路1号江苏大学','尽快发货',NULL);
INSERT INTO order_item (order_id,goods_id,spec_id,goods_name,spec_name,main_image,price,num) VALUES
(1,1,1,'星耀 Pro 5G 智能手机','12GB+256GB 曜石黑','/images/goods/phone1.jpg',3999.00,1),
(1,6,11,'静噪 Pro 无线降噪耳机','曜石黑 标准版','/images/goods/earphone1.jpg',599.00,1);
