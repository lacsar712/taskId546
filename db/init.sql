-- 美食管理系统数据库初始化脚本
-- 设置字符集
SET NAMES utf8mb4;
SET CHARACTER SET utf8mb4;

-- 创建数据库（如果不存在）
CREATE DATABASE IF NOT EXISTS food_management
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE food_management;

-- ===========================================
-- 用户表
-- ===========================================
CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '用户ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(100) NOT NULL COMMENT '密码',
    nickname VARCHAR(50) COMMENT '昵称',
    email VARCHAR(100) COMMENT '邮箱',
    phone VARCHAR(20) COMMENT '手机号',
    avatar VARCHAR(255) COMMENT '头像URL',
    role VARCHAR(20) DEFAULT 'USER' COMMENT '角色(ADMIN/USER)',
    status INT DEFAULT 1 COMMENT '状态(1:启用 0:禁用)',
    deleted INT DEFAULT 0 COMMENT '删除标记(0:未删除 1:已删除)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_username (username),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- ===========================================
-- 美食分类表
-- ===========================================
CREATE TABLE IF NOT EXISTS food_category (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '分类ID',
    name VARCHAR(50) NOT NULL COMMENT '分类名称',
    description VARCHAR(255) COMMENT '描述',
    icon VARCHAR(255) COMMENT '图标',
    sort_order INT DEFAULT 0 COMMENT '排序',
    status INT DEFAULT 1 COMMENT '状态(1:启用 0:禁用)',
    deleted INT DEFAULT 0 COMMENT '删除标记',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_status (status),
    INDEX idx_sort (sort_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='美食分类表';

-- ===========================================
-- 美食表
-- ===========================================
CREATE TABLE IF NOT EXISTS food (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '美食ID',
    name VARCHAR(100) NOT NULL COMMENT '美食名称',
    category_id BIGINT NOT NULL COMMENT '分类ID',
    description TEXT COMMENT '简介',
    image VARCHAR(255) COMMENT '图片URL',
    price DECIMAL(10,2) COMMENT '参考价格',
    cooking_time VARCHAR(50) COMMENT '烹饪时间',
    difficulty VARCHAR(20) COMMENT '难度(简单/中等/困难)',
    ingredients TEXT COMMENT '食材',
    steps TEXT COMMENT '做法步骤',
    tips TEXT COMMENT '小贴士',
    view_count INT DEFAULT 0 COMMENT '浏览量',
    favorite_count INT DEFAULT 0 COMMENT '收藏数',
    avg_rating DECIMAL(3,2) DEFAULT 0.00 COMMENT '平均评分',
    status INT DEFAULT 1 COMMENT '状态(1:启用 0:禁用)',
    creator_id BIGINT COMMENT '创建者ID',
    deleted INT DEFAULT 0 COMMENT '删除标记',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_category (category_id),
    INDEX idx_status (status),
    INDEX idx_creator (creator_id),
    FULLTEXT INDEX ft_name_desc (name, description)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='美食表';

-- ===========================================
-- 美食评价表
-- ===========================================
CREATE TABLE IF NOT EXISTS food_review (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '评价ID',
    food_id BIGINT NOT NULL COMMENT '美食ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    rating DECIMAL(2,1) NOT NULL COMMENT '评分(1-5)',
    content TEXT COMMENT '评价内容',
    images VARCHAR(1000) COMMENT '图片URLs(JSON)',
    status INT DEFAULT 1 COMMENT '状态(1:正常 0:隐藏)',
    deleted INT DEFAULT 0 COMMENT '删除标记',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_food (food_id),
    INDEX idx_user (user_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='美食评价表';

-- ===========================================
-- 美食收藏表
-- ===========================================
CREATE TABLE IF NOT EXISTS food_favorite (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '收藏ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    food_id BIGINT NOT NULL COMMENT '美食ID',
    deleted INT DEFAULT 0 COMMENT '删除标记',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE INDEX idx_user_food (user_id, food_id),
    INDEX idx_user (user_id),
    INDEX idx_food (food_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='美食收藏表';

-- ===========================================
-- 初始数据 - 用户
-- 密码: 123456 (BCrypt加密)
-- ===========================================
INSERT INTO sys_user (username, password, nickname, email, role, status) VALUES
('admin', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '系统管理员', 'admin@food.com', 'ADMIN', 1),
('user', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '美食爱好者', 'user@food.com', 'USER', 1),
('foodie', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '吃货小王', 'foodie@food.com', 'USER', 1),
('chef', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '大厨老李', 'chef@food.com', 'USER', 1);

-- ===========================================
-- 初始数据 - 分类
-- ===========================================
INSERT INTO food_category (name, description, icon, sort_order, status) VALUES
('川菜', '川菜以麻辣著称，口味丰富多样', 'el-icon-hot-water', 1, 1),
('粤菜', '粤菜注重原汁原味，清淡鲜美', 'el-icon-food', 2, 1),
('湘菜', '湘菜以辣味浓重、酸辣著称', 'el-icon-dish', 3, 1),
('鲁菜', '鲁菜咸鲜为主，讲究火候', 'el-icon-chicken', 4, 1),
('西餐', '西方国家的美食文化', 'el-icon-coffee', 5, 1),
('日料', '日本传统料理，精致健康', 'el-icon-ice-cream', 6, 1),
('甜点', '各类甜品、蛋糕、冰品', 'el-icon-ice-cream-round', 7, 1),
('饮品', '各类饮料、奶茶、咖啡', 'el-icon-coffee-cup', 8, 1);

-- ===========================================
-- 初始数据 - 美食
-- ===========================================
INSERT INTO food (name, category_id, description, image, price, cooking_time, difficulty, ingredients, steps, tips, view_count, favorite_count, avg_rating, creator_id) VALUES
-- 川菜
('麻婆豆腐', 1, '麻婆豆腐是四川省传统名菜之一，属于川菜。主要原料为配料和豆腐，材料主要有豆腐、牛肉末、辣椒和花椒等。麻来自花椒，辣来自辣椒，这道菜突出了川菜"麻辣"的特点。', 'https://images.unsplash.com/photo-1582878826629-29b7ad1cdc43?w=400', 28.00, '20分钟', '中等', '嫩豆腐400g、牛肉末100g、郫县豆瓣酱2勺、花椒粉1勺、蒜末适量、姜末适量、葱花适量、生抽1勺、料酒1勺', '1. 豆腐切小块，用盐水浸泡10分钟\n2. 锅中热油，下牛肉末炒散\n3. 加入豆瓣酱炒出红油\n4. 加入适量水烧开，放入豆腐\n5. 小火煮5分钟，勾芡\n6. 撒上花椒粉和葱花即可', '豆腐要选嫩豆腐，用盐水泡一下不容易碎', 156, 23, 4.60, 1),

('水煮鱼', 1, '水煮鱼是一道源自重庆的著名川菜，以麻辣鲜香著称。选用新鲜草鱼或黑鱼为主料，配以豆芽、青笋等蔬菜，鱼肉鲜嫩，汤汁浓郁。', 'https://images.unsplash.com/photo-1534422298391-e4f8c172dddb?w=400', 68.00, '40分钟', '困难', '草鱼1条(约1000g)、豆芽200g、干辣椒50g、花椒2勺、蒜6瓣、姜1块、料酒2勺、淀粉适量', '1. 鱼肉切片，加料酒、盐、蛋清、淀粉腌制15分钟\n2. 豆芽焯水铺在碗底\n3. 鱼片滑油至变白捞出\n4. 锅中热油，爆香辣椒花椒\n5. 加入高汤煮开，下鱼片\n6. 淋上热油即可', '鱼片要顺着纹路切，腌制时加蛋清更嫩滑', 234, 45, 4.80, 1),

('宫保鸡丁', 1, '宫保鸡丁是一道闻名中外的特色传统名菜，选用鸡肉为主料，佐以花生米、黄瓜、辣椒等辅料烹制而成，味道鲜辣，色泽诱人。', 'https://images.unsplash.com/photo-1525755662778-989d0524087e?w=400', 38.00, '25分钟', '简单', '鸡胸肉300g、花生米50g、黄瓜半根、干辣椒10个、蒜3瓣、姜适量、料酒1勺、生抽2勺、糖1勺、醋半勺', '1. 鸡肉切丁，加料酒、淀粉腌制10分钟\n2. 花生米炸至金黄备用\n3. 锅中热油，下鸡丁滑炒至变色\n4. 加入干辣椒、姜蒜爆香\n5. 倒入调好的料汁翻炒均匀\n6. 最后加入花生米拌匀即可', '花生米最后放，保持酥脆口感', 189, 38, 4.50, 1),

-- 粤菜
('白切鸡', 2, '白切鸡是一道经典的广东名菜，以其皮爽肉滑、原汁原味而著称。选用三黄鸡，配以姜葱蘸料，是粤菜中最能体现食材原味的代表作。', 'https://images.unsplash.com/photo-1598103442097-8b74394b95c6?w=400', 58.00, '45分钟', '中等', '三黄鸡1只(约1200g)、姜1大块、葱3根、花雕酒1勺、盐适量', '1. 鸡洗净，放入沸水中汆烫\n2. 转小火慢煮20分钟\n3. 关火焖15分钟\n4. 取出放入冰水中浸泡\n5. 切块装盘\n6. 配以姜葱蘸料即可', '煮鸡时水不要沸腾太厉害，保持微沸即可', 312, 67, 4.90, 1),

('清蒸鲈鱼', 2, '清蒸鲈鱼是一道传统名菜，以鲈鱼为主料，加上葱丝、姜丝清蒸而成，突出鱼的鲜味，是粤菜中的经典代表。', 'https://images.unsplash.com/photo-1519708227418-c8fd9a32b7a2?w=400', 78.00, '20分钟', '简单', '鲈鱼1条(约500g)、姜丝适量、葱丝适量、料酒1勺、蒸鱼豉油2勺、油适量', '1. 鲈鱼处理干净，在鱼身划几刀\n2. 放上姜片、葱段，淋上料酒\n3. 水开后大火蒸8-10分钟\n4. 取出倒掉蒸出的水\n5. 放上姜葱丝，淋上蒸鱼豉油\n6. 烧热油浇在鱼身上即可', '蒸的时间要根据鱼的大小调整，不要蒸过头', 267, 52, 4.70, 1),

-- 湘菜
('剁椒鱼头', 3, '剁椒鱼头是湖南传统名菜，以鲢鱼头为主料，配以剁椒蒸制而成，色泽红亮，味道鲜辣，是湘菜中最具代表性的菜肴之一。', 'https://images.unsplash.com/photo-1544551763-46a013bb70d5?w=400', 88.00, '30分钟', '中等', '鲢鱼头1个(约800g)、剁椒100g、姜末适量、蒜末适量、葱花适量、料酒2勺、蒸鱼豉油1勺', '1. 鱼头洗净对半切开\n2. 加料酒、盐腌制15分钟\n3. 铺上剁椒、姜蒜末\n4. 水开后大火蒸15分钟\n5. 撒上葱花\n6. 浇上热油即可', '剁椒要铺均匀，蒸的时间不要太长', 198, 41, 4.65, 1),

-- 鲁菜
('糖醋里脊', 4, '糖醋里脊是一道色香味俱全的传统名菜，属于鲁菜或淮扬菜。以猪里脊肉为主料，配以面糊炸至金黄，再浇上糖醋汁，酸甜可口。', 'https://images.unsplash.com/photo-1529692236671-f1f6cf9683ba?w=400', 42.00, '30分钟', '中等', '猪里脊300g、面粉50g、淀粉50g、鸡蛋1个、番茄酱3勺、白醋2勺、白糖3勺、盐适量', '1. 里脊切条，加盐腌制10分钟\n2. 面粉、淀粉、蛋调成糊\n3. 里脊裹糊炸至金黄\n4. 复炸一次更酥脆\n5. 锅中调糖醋汁\n6. 倒入里脊快速翻炒即可', '复炸可以让外皮更酥脆，糖醋汁要快速裹上', 245, 56, 4.55, 1),

-- 西餐
('意大利肉酱面', 5, '意大利肉酱面是一道经典的西餐主食，以意大利面条为主料，配以番茄肉酱，口感丰富，营养均衡，深受各年龄段人群喜爱。', 'https://images.unsplash.com/photo-1551183053-bf91a1d81141?w=400', 35.00, '35分钟', '简单', '意面200g、牛肉末150g、番茄2个、洋葱半个、蒜3瓣、番茄酱2勺、黑胡椒适量、盐适量、橄榄油适量', '1. 意面按包装说明煮熟\n2. 番茄去皮切丁\n3. 洋葱、蒜切末\n4. 锅中热油炒牛肉末\n5. 加入洋葱蒜末、番茄丁翻炒\n6. 加番茄酱、盐调味\n7. 浇在面条上即可', '煮面时加点盐和油，面条更入味不粘连', 178, 34, 4.40, 1),

('牛排', 5, '牛排是西餐中最具代表性的主菜，选用优质牛肉，经过精心烹制，外焦里嫩，配以黑椒汁或蘑菇酱，是高档餐厅的必备菜品。', 'https://images.unsplash.com/photo-1546833998-877b37c2e5c6?w=400', 128.00, '20分钟', '中等', '牛排1块(约200g)、黄油20g、蒜2瓣、迷迭香适量、黑胡椒适量、海盐适量', '1. 牛排提前取出回温\n2. 两面撒上盐和黑胡椒\n3. 平底锅高温烧热\n4. 放入牛排每面煎1-2分钟\n5. 加入黄油、蒜、迷迭香\n6. 用勺子浇油增香\n7. 静置3分钟后切片', '牛排要提前回温，煎的时候不要频繁翻动', 356, 89, 4.85, 1),

-- 日料
('寿司拼盘', 6, '寿司是日本传统料理的代表，以醋饭为基础，配以新鲜海鲜、蔬菜等食材，造型精美，口感清新，是健康美食的代表。', 'https://images.unsplash.com/photo-1579871494447-9811cf80d66c?w=400', 98.00, '45分钟', '困难', '寿司米200g、紫菜5张、三文鱼100g、金枪鱼100g、虾4只、黄瓜1根、鸡蛋2个、寿司醋2勺', '1. 米饭蒸熟，拌入寿司醋放凉\n2. 海鲜切片，黄瓜切条\n3. 鸡蛋摊成蛋皮切条\n4. 紫菜铺上米饭和食材\n5. 卷紧后切成段\n6. 摆盘装饰即可', '米饭要放凉再拌醋，卷的时候要压紧', 289, 63, 4.75, 1),

('拉面', 6, '日式拉面以浓郁的汤头和劲道的面条著称，配以叉烧、溏心蛋、葱花等配料，是日本最受欢迎的快餐之一。', 'https://images.unsplash.com/photo-1557872943-16a5ac26437e?w=400', 45.00, '2小时', '困难', '拉面150g、猪骨500g、叉烧肉3片、溏心蛋1个、葱花适量、姜2片、蒜3瓣、酱油2勺、味噌1勺', '1. 猪骨熬汤2小时\n2. 面条煮熟捞出\n3. 汤中加入酱油、味噌调味\n4. 面条放入碗中\n5. 浇上热汤\n6. 摆上叉烧、蛋、葱花', '汤头是关键，要耐心熬制才够浓郁', 234, 48, 4.60, 1),

-- 甜点
('提拉米苏', 7, '提拉米苏是意大利经典甜点，以浓缩咖啡、马斯卡彭芝士、手指饼干为主要原料，口感丝滑，咖啡香浓郁，是甜品中的贵族。', 'https://images.unsplash.com/photo-1571877227200-a0d98ea607e9?w=400', 38.00, '30分钟', '中等', '马斯卡彭芝士250g、浓缩咖啡100ml、手指饼干200g、蛋黄3个、糖60g、可可粉适量', '1. 蛋黄加糖打发\n2. 加入马斯卡彭拌匀\n3. 手指饼干蘸咖啡铺底\n4. 铺上芝士糊\n5. 重复一层\n6. 冷藏4小时，撒可可粉', '冷藏时间够才够入味，可可粉吃前再撒', 167, 42, 4.70, 1),

('芒果班戟', 7, '芒果班戟是一道源自香港的人气甜点，以薄薄的班戟皮包裹新鲜芒果和奶油，口感清新，是夏日消暑的最佳选择。', 'https://images.unsplash.com/photo-1565958011703-44f9829ba187?w=400', 28.00, '20分钟', '简单', '低筋面粉50g、鸡蛋2个、牛奶120ml、糖20g、淡奶油150ml、芒果2个', '1. 蛋液加糖搅匀\n2. 加入面粉、牛奶拌成糊\n3. 平底锅摊成薄饼\n4. 淡奶油打发\n5. 芒果切块\n6. 饼皮包入奶油和芒果', '饼皮要薄，奶油要打到硬性发泡', 198, 51, 4.55, 1),

-- 饮品
('珍珠奶茶', 8, '珍珠奶茶起源于台湾，以红茶为基底，加入牛奶和Q弹的珍珠，口感丰富，甜度可调，是年轻人最喜爱的饮品之一。', 'https://images.unsplash.com/photo-1558857563-b371033873b8?w=400', 15.00, '30分钟', '简单', '红茶包2个、牛奶200ml、珍珠50g、糖适量、水300ml', '1. 珍珠煮熟泡糖水\n2. 红茶泡好放凉\n3. 加入牛奶、糖调味\n4. 杯中放入珍珠\n5. 倒入奶茶\n6. 加冰块即可', '珍珠煮好后泡在糖水里更Q弹', 456, 123, 4.80, 1),

('卡布奇诺', 8, '卡布奇诺是意大利传统的咖啡饮品，以浓缩咖啡为基底，加入蒸汽牛奶和奶泡，口感醇厚顺滑，是咖啡爱好者的最爱。', 'https://images.unsplash.com/photo-1572442388796-11668a67e53d?w=400', 28.00, '10分钟', '中等', '浓缩咖啡30ml、牛奶150ml、可可粉少许', '1. 萃取一份浓缩咖啡\n2. 牛奶蒸汽打发成奶泡\n3. 将咖啡倒入杯中\n4. 缓缓倒入奶泡\n5. 撒上可可粉装饰', '奶泡要细腻绵密，倒入时要缓慢', 234, 67, 4.65, 1);

-- ===========================================
-- 初始数据 - 评价
-- ===========================================
INSERT INTO food_review (food_id, user_id, rating, content, status) VALUES
(1, 2, 5.0, '非常正宗的麻婆豆腐，麻辣鲜香，豆腐入味，强烈推荐！', 1),
(1, 3, 4.5, '味道很好，就是对我来说稍微有点辣，下次会少放点辣椒', 1),
(2, 2, 5.0, '水煮鱼太棒了！鱼肉鲜嫩，汤汁浓郁，真的是超级下饭', 1),
(2, 4, 4.5, '做法很详细，跟着做出来味道很不错，就是工序有点复杂', 1),
(4, 2, 5.0, '白切鸡做得很成功，皮爽肉滑，保持了鸡肉的原汁原味', 1),
(4, 3, 5.0, '第一次做白切鸡就成功了，沾着姜葱蘸料特别香', 1),
(9, 2, 5.0, '在家也能做出餐厅水准的牛排了，外焦里嫩，太满意了！', 1),
(9, 4, 4.5, '牛排很好吃，就是火候不太好把握，需要多练习', 1),
(14, 2, 5.0, '珍珠奶茶做得很成功，珍珠Q弹，奶茶香浓，比外面买的还好喝', 1),
(14, 3, 4.5, '自己做的奶茶更健康，糖量可以自己控制，很棒', 1);

-- ===========================================
-- 美食浏览历史表
-- ===========================================
CREATE TABLE IF NOT EXISTS food_browse_history (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '浏览历史ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    food_id BIGINT NOT NULL COMMENT '美食ID',
    browse_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '浏览时间',
    deleted INT DEFAULT 0 COMMENT '删除标记',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE INDEX idx_user_food (user_id, food_id),
    INDEX idx_user (user_id),
    INDEX idx_food (food_id),
    INDEX idx_browse_time (browse_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='美食浏览历史表';

-- ===========================================
-- 初始数据 - 收藏
-- ===========================================
INSERT INTO food_favorite (user_id, food_id) VALUES
(2, 1), (2, 2), (2, 4), (2, 9), (2, 14),
(3, 1), (3, 4), (3, 10), (3, 12), (3, 14),
(4, 2), (4, 5), (4, 9), (4, 11), (4, 15);
