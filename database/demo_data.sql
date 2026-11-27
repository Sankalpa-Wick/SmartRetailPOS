USE smart_retail_pos;

-- Categories
INSERT INTO categories(category_name, description, status) VALUES
('Beverages','Soft drinks, water, tea and milk','ACTIVE'),
('Food','Packaged food and groceries','ACTIVE'),
('Household','Cleaning and household products','ACTIVE'),
('Personal Care','Soap, shampoo and hygiene products','ACTIVE'),
('Stationery','School and office supplies','ACTIVE'),
('Electronics','Small electrical accessories','ACTIVE')
ON DUPLICATE KEY UPDATE description=VALUES(description), status='ACTIVE';

-- Suppliers (insert only when the company name is not already present)
INSERT INTO suppliers(supplier_name,contact_person,phone,email,address,status)
SELECT 'Ceylon Wholesale Traders','Kamal Perera','0771234001','sales@ceylonwholesale.lk','Colombo 11','ACTIVE'
WHERE NOT EXISTS (SELECT 1 FROM suppliers WHERE supplier_name='Ceylon Wholesale Traders');
INSERT INTO suppliers(supplier_name,contact_person,phone,email,address,status)
SELECT 'Negombo Food Distributors','Nimal Fernando','0771234002','orders@negombofood.lk','Negombo','ACTIVE'
WHERE NOT EXISTS (SELECT 1 FROM suppliers WHERE supplier_name='Negombo Food Distributors');
INSERT INTO suppliers(supplier_name,contact_person,phone,email,address,status)
SELECT 'Lanka Home Products','Saman Silva','0771234003','info@lankahome.lk','Wattala','ACTIVE'
WHERE NOT EXISTS (SELECT 1 FROM suppliers WHERE supplier_name='Lanka Home Products');
INSERT INTO suppliers(supplier_name,contact_person,phone,email,address,status)
SELECT 'Metro Office Supplies','Fathima Rizna','0771234004','sales@metrooffice.lk','Colombo 02','ACTIVE'
WHERE NOT EXISTS (SELECT 1 FROM suppliers WHERE supplier_name='Metro Office Supplies');

-- Customers
INSERT INTO customers(customer_name,phone,email,address)
SELECT 'Kasun Perera','0775551001','kasun@example.com','Negombo'
WHERE NOT EXISTS (SELECT 1 FROM customers WHERE phone='0775551001');
INSERT INTO customers(customer_name,phone,email,address)
SELECT 'Nadeesha Silva','0775551002','nadeesha@example.com','Katana'
WHERE NOT EXISTS (SELECT 1 FROM customers WHERE phone='0775551002');
INSERT INTO customers(customer_name,phone,email,address)
SELECT 'Mohamed Irfan','0775551003','irfan@example.com','Kochchikade'
WHERE NOT EXISTS (SELECT 1 FROM customers WHERE phone='0775551003');
INSERT INTO customers(customer_name,phone,email,address)
SELECT 'Tharushi Fernando','0775551004','tharushi@example.com','Seeduwa'
WHERE NOT EXISTS (SELECT 1 FROM customers WHERE phone='0775551004');

-- Products. Running this script again refreshes product details without duplicating barcodes.
INSERT INTO products(category_id,supplier_id,product_name,barcode,buying_price,selling_price,quantity,minimum_stock,expiry_date,status) VALUES
((SELECT category_id FROM categories WHERE category_name='Beverages'),(SELECT supplier_id FROM suppliers WHERE supplier_name='Ceylon Wholesale Traders' LIMIT 1),'Coca Cola 1L','479100100001',280.00,350.00,48,10,'2027-03-31','ACTIVE'),
((SELECT category_id FROM categories WHERE category_name='Beverages'),(SELECT supplier_id FROM suppliers WHERE supplier_name='Ceylon Wholesale Traders' LIMIT 1),'Sprite 1L','479100100002',270.00,340.00,35,10,'2027-03-31','ACTIVE'),
((SELECT category_id FROM categories WHERE category_name='Beverages'),(SELECT supplier_id FROM suppliers WHERE supplier_name='Negombo Food Distributors' LIMIT 1),'Fresh Milk 1L','479100100003',330.00,410.00,18,8,'2026-10-15','ACTIVE'),
((SELECT category_id FROM categories WHERE category_name='Beverages'),(SELECT supplier_id FROM suppliers WHERE supplier_name='Ceylon Wholesale Traders' LIMIT 1),'Drinking Water 1.5L','479100100004',90.00,130.00,60,15,'2027-06-30','ACTIVE'),
((SELECT category_id FROM categories WHERE category_name='Food'),(SELECT supplier_id FROM suppliers WHERE supplier_name='Negombo Food Distributors' LIMIT 1),'Cream Cracker 500g','479100200001',240.00,310.00,40,10,'2027-01-31','ACTIVE'),
((SELECT category_id FROM categories WHERE category_name='Food'),(SELECT supplier_id FROM suppliers WHERE supplier_name='Negombo Food Distributors' LIMIT 1),'Chocolate Biscuit 100g','479100200002',120.00,160.00,55,12,'2027-02-28','ACTIVE'),
((SELECT category_id FROM categories WHERE category_name='Food'),(SELECT supplier_id FROM suppliers WHERE supplier_name='Negombo Food Distributors' LIMIT 1),'White Sugar 1kg','479100200003',255.00,295.00,25,8,'2027-08-31','ACTIVE'),
((SELECT category_id FROM categories WHERE category_name='Food'),(SELECT supplier_id FROM suppliers WHERE supplier_name='Negombo Food Distributors' LIMIT 1),'Red Raw Rice 5kg','479100200004',1050.00,1250.00,14,5,'2027-09-30','ACTIVE'),
((SELECT category_id FROM categories WHERE category_name='Household'),(SELECT supplier_id FROM suppliers WHERE supplier_name='Lanka Home Products' LIMIT 1),'Dishwash Liquid 500ml','479100300001',290.00,375.00,22,6,NULL,'ACTIVE'),
((SELECT category_id FROM categories WHERE category_name='Household'),(SELECT supplier_id FROM suppliers WHERE supplier_name='Lanka Home Products' LIMIT 1),'Washing Powder 1kg','479100300002',520.00,650.00,16,5,NULL,'ACTIVE'),
((SELECT category_id FROM categories WHERE category_name='Personal Care'),(SELECT supplier_id FROM suppliers WHERE supplier_name='Lanka Home Products' LIMIT 1),'Herbal Shampoo 180ml','479100400001',420.00,540.00,12,5,'2028-01-31','ACTIVE'),
((SELECT category_id FROM categories WHERE category_name='Personal Care'),(SELECT supplier_id FROM suppliers WHERE supplier_name='Lanka Home Products' LIMIT 1),'Bathing Soap 100g','479100400002',135.00,180.00,50,12,'2028-03-31','ACTIVE'),
((SELECT category_id FROM categories WHERE category_name='Stationery'),(SELECT supplier_id FROM suppliers WHERE supplier_name='Metro Office Supplies' LIMIT 1),'Blue Ballpoint Pen','479100500001',35.00,60.00,100,20,NULL,'ACTIVE'),
((SELECT category_id FROM categories WHERE category_name='Stationery'),(SELECT supplier_id FROM suppliers WHERE supplier_name='Metro Office Supplies' LIMIT 1),'A4 Exercise Book 120pg','479100500002',160.00,220.00,45,10,NULL,'ACTIVE'),
((SELECT category_id FROM categories WHERE category_name='Electronics'),(SELECT supplier_id FROM suppliers WHERE supplier_name='Metro Office Supplies' LIMIT 1),'LED Bulb 12W','479100600001',450.00,590.00,4,6,NULL,'ACTIVE'),
((SELECT category_id FROM categories WHERE category_name='Electronics'),(SELECT supplier_id FROM suppliers WHERE supplier_name='Metro Office Supplies' LIMIT 1),'USB Type-C Cable 1m','479100600002',380.00,550.00,0,5,NULL,'ACTIVE')
ON DUPLICATE KEY UPDATE
 category_id=VALUES(category_id), supplier_id=VALUES(supplier_id), product_name=VALUES(product_name),
 buying_price=VALUES(buying_price), selling_price=VALUES(selling_price), minimum_stock=VALUES(minimum_stock),
 expiry_date=VALUES(expiry_date), status='ACTIVE';

-- Verify inserted demo information
SELECT COUNT(*) AS active_products FROM products WHERE status='ACTIVE';
SELECT product_name,barcode,quantity,minimum_stock,
       CASE WHEN quantity=0 THEN 'OUT OF STOCK' WHEN quantity<=minimum_stock THEN 'LOW STOCK' ELSE 'OK' END AS stock_state
FROM products WHERE status='ACTIVE' ORDER BY product_name;
