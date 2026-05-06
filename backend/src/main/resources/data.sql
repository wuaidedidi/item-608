MERGE INTO users (user_id, username, password, nickname, email, phone, avatar, role, status) KEY(user_id)
VALUES (1, 'admin', 'temp', '系统管理员', 'admin@example.com', NULL, NULL, 'ADMIN', 1);

MERGE INTO users (user_id, username, password, nickname, email, phone, avatar, role, status) KEY(user_id)
VALUES (2, 'user1', 'temp', '测试用户', 'user1@example.com', NULL, NULL, 'USER', 1);

MERGE INTO categories (category_id, category_name, description) KEY(category_id)
VALUES (1, '电子产品', '手机、电脑、平板等电子设备');
MERGE INTO categories (category_id, category_name, description) KEY(category_id)
VALUES (2, '服装服饰', '男装、女装、童装等各类服饰');
MERGE INTO categories (category_id, category_name, description) KEY(category_id)
VALUES (3, '食品饮料', '零食、饮品、生鲜食品');
MERGE INTO categories (category_id, category_name, description) KEY(category_id)
VALUES (4, '家居用品', '家具、家纺、厨具等');
MERGE INTO categories (category_id, category_name, description) KEY(category_id)
VALUES (5, '运动户外', '运动器材、户外装备');

MERGE INTO products (product_id, product_name, description, price, stock, category_id, cover_image, status) KEY(product_id)
VALUES (1, 'iPhone 15 Pro Max', '苹果最新旗舰手机，A17 Pro芯片，钛金属边框', 9999.00, 100, 1, NULL, 1);

MERGE INTO products (product_id, product_name, description, price, stock, category_id, cover_image, status) KEY(product_id)
VALUES (2, 'MacBook Pro 14英寸', 'M3 Pro芯片，18GB内存，512GB固态硬盘', 16999.00, 50, 1, NULL, 1);

MERGE INTO products (product_id, product_name, description, price, stock, category_id, cover_image, status) KEY(product_id)
VALUES (3, 'AirPods Pro 2', '主动降噪无线耳机，支持空间音频', 1899.00, 200, 1, NULL, 1);

MERGE INTO products (product_id, product_name, description, price, stock, category_id, cover_image, status) KEY(product_id)
VALUES (4, '男士休闲夹克', '春秋款纯棉休闲外套，舒适透气', 299.00, 500, 2, NULL, 1);

MERGE INTO products (product_id, product_name, description, price, stock, category_id, cover_image, status) KEY(product_id)
VALUES (5, '女士连衣裙', '修身显瘦A字裙，优雅时尚', 399.00, 300, 2, NULL, 1);

MERGE INTO products (product_id, product_name, description, price, stock, category_id, cover_image, status) KEY(product_id)
VALUES (6, '坚果礼盒装', '混合坚果大礼包，健康美味', 168.00, 1000, 3, NULL, 1);

MERGE INTO products (product_id, product_name, description, price, stock, category_id, cover_image, status) KEY(product_id)
VALUES (7, '智能扫地机器人', '激光导航，自动回充，APP远程控制', 2599.00, 80, 4, NULL, 1);

MERGE INTO products (product_id, product_name, description, price, stock, category_id, cover_image, status) KEY(product_id)
VALUES (8, '跑步机家用款', '可折叠静音跑步机，多档速度调节', 1999.00, 60, 5, NULL, 1);

MERGE INTO orders (order_id, order_no, customer_name, customer_phone, shipping_address, total_amount, status) KEY(order_id)
VALUES (1, 'ORD20240101001', '张三', '13800138001', '北京市朝阳区望京街道1号楼', 11898.00, 3);

MERGE INTO orders (order_id, order_no, customer_name, customer_phone, shipping_address, total_amount, status) KEY(order_id)
VALUES (2, 'ORD20240102001', '李四', '13800138002', '上海市浦东新区陆家嘴金融中心', 1899.00, 2);

MERGE INTO orders (order_id, order_no, customer_name, customer_phone, shipping_address, total_amount, status) KEY(order_id)
VALUES (3, 'ORD20240103001', '王五', '13800138003', '广州市天河区珠江新城', 16999.00, 1);

MERGE INTO orders (order_id, order_no, customer_name, customer_phone, shipping_address, total_amount, status) KEY(order_id)
VALUES (4, 'ORD20240104001', '赵六', '13800138004', '深圳市南山区科技园', 698.00, 0);

MERGE INTO order_items (item_id, order_id, product_id, product_name, product_price, quantity, subtotal) KEY(item_id)
VALUES (1, 1, 1, 'iPhone 15 Pro Max', 9999.00, 1, 9999.00);

MERGE INTO order_items (item_id, order_id, product_id, product_name, product_price, quantity, subtotal) KEY(item_id)
VALUES (2, 1, 3, 'AirPods Pro 2', 1899.00, 1, 1899.00);

MERGE INTO order_items (item_id, order_id, product_id, product_name, product_price, quantity, subtotal) KEY(item_id)
VALUES (3, 2, 3, 'AirPods Pro 2', 1899.00, 1, 1899.00);

MERGE INTO order_items (item_id, order_id, product_id, product_name, product_price, quantity, subtotal) KEY(item_id)
VALUES (4, 3, 2, 'MacBook Pro 14英寸', 16999.00, 1, 16999.00);

MERGE INTO order_items (item_id, order_id, product_id, product_name, product_price, quantity, subtotal) KEY(item_id)
VALUES (5, 4, 4, '男士休闲夹克', 299.00, 1, 299.00);

MERGE INTO order_items (item_id, order_id, product_id, product_name, product_price, quantity, subtotal) KEY(item_id)
VALUES (6, 4, 5, '女士连衣裙', 399.00, 1, 399.00);
