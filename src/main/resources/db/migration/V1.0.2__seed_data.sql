-- Seed Customer User (password: 123456 -> BCrypt hashed)
INSERT INTO `user` (`id`, `email`, `password`, `full_name`, `phone`, `address`, `status`) VALUES 
(2, 'customer@coretech.com', '$2a$10$tEx6G9D8.7C8fX5XqFfIu.Wb5sEez.5.VszF1uEa6lQ8a2F5x/XlC', 'John Doe', '0987654321', '123 E-Commerce Street', 'ACTIVE');

-- Link Customer with CUSTOMER role
INSERT INTO `user_roles` (`user_id`, `role_id`) VALUES (2, 2);

-- Seed Brands
INSERT INTO `brand` (`id`, `name`, `description`, `country`) VALUES 
(1, 'Apple', 'Consumer electronics and software giant', 'USA'),
(2, 'Samsung', 'Multinational electronics corporation', 'South Korea'),
(3, 'Sony', 'Diversified electronics and entertainment company', 'Japan'),
(4, 'Dell', 'Computer technology company', 'USA'),
(5, 'HP', 'Information technology company', 'USA');

-- Seed Categories
INSERT INTO `category` (`id`, `name`, `description`, `status`) VALUES 
(1, 'Smartphones', 'Mobile cellular devices', 'ACTIVE'),
(2, 'Laptops', 'Portable personal computers', 'ACTIVE'),
(3, 'Accessories', 'Computer and phone accessories', 'ACTIVE'),
(4, 'Audio', 'Headphones, earphones, and speakers', 'ACTIVE');

-- Seed Products
INSERT INTO `product` (`id`, `name`, `description`, `price`, `stock_quantity`, `thumbnail_url`, `category_id`, `brand_id`, `status`) VALUES 
(1, 'iPhone 15 Pro Max', 'Apple iPhone 15 Pro Max 256GB Titanium', 1200.00, 50, 'https://example.com/iphone15.jpg', 1, 1, 'ACTIVE'),
(2, 'Galaxy S24 Ultra', 'Samsung Galaxy S24 Ultra 512GB Grey', 1100.00, 40, 'https://example.com/s24.jpg', 1, 2, 'ACTIVE'),
(3, 'Dell XPS 15', 'Dell XPS 15 9530 Laptop Core i9 32GB 1TB', 1800.00, 20, 'https://example.com/xps15.jpg', 2, 4, 'ACTIVE'),
(4, 'Sony WH-1000XM5', 'Sony Wireless Noise Cancelling Headphones WH-1000XM5', 350.00, 30, 'https://example.com/wh1000xm5.jpg', 4, 3, 'ACTIVE'),
(5, 'AirPods Pro 2', 'Apple AirPods Pro 2nd Gen Wireless Earphones', 250.00, 100, 'https://example.com/airpods.jpg', 4, 1, 'ACTIVE');

-- Seed Product Images
INSERT INTO `product_image` (`id`, `image_url`, `product_id`) VALUES 
(1, 'https://example.com/iphone15_back.jpg', 1),
(2, 'https://example.com/iphone15_side.jpg', 1),
(3, 'https://example.com/wh1000xm5_case.jpg', 4);

-- Seed Cart & Cart Items for customer
INSERT INTO `cart` (`id`, `user_id`) VALUES (1, 2);
INSERT INTO `cart_item` (`id`, `cart_id`, `product_id`, `quantity`, `price_at_time`) VALUES 
(1, 1, 5, 1, 250.00);

-- Seed a completed order, payment, and review history
INSERT INTO `order` (`id`, `user_id`, `total_amount`, `status`, `shipping_address`, `phone`) VALUES 
(1, 2, 350.00, 'COMPLETED', '123 E-Commerce Street', '0987654321');

INSERT INTO `order_item` (`id`, `order_id`, `product_id`, `quantity`, `price_at_time`, `subtotal`) VALUES 
(1, 1, 4, 1, 350.00, 350.00);

INSERT INTO `payment` (`id`, `order_id`, `payment_method`, `payment_status`, `amount`, `transaction_id`) VALUES 
(1, 1, 'BANK_TRANSFER', 'PAID', 350.00, 'TXN_SEED_999');

INSERT INTO `review` (`id`, `rating`, `comment`, `user_id`, `product_id`) VALUES 
(1, 5, 'Incredible sound and noise cancelling performance! Very comfortable.', 2, 4);
