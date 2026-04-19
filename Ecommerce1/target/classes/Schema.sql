BEGIN TRANSACTION;
CREATE TABLE IF NOT EXISTS AdminUser (
  adminID INTEGER PRIMARY KEY AUTOINCREMENT,
  name TEXT,
  email TEXT UNIQUE
);
CREATE TABLE IF NOT EXISTS Alert (
  alertID INTEGER PRIMARY KEY AUTOINCREMENT,
  alertType TEXT,
  severity TEXT,
  message TEXT,
  createdAt TEXT DEFAULT CURRENT_TIMESTAMP,
  entityType TEXT,
  entityID INTEGER,
  isResolved INTEGER DEFAULT 0,
  resolvedBy INTEGER,
  resolvedAt TEXT,
  sourceAnomalyID INTEGER,
  FOREIGN KEY (resolvedBy) REFERENCES FUser(userID),
  FOREIGN KEY (sourceAnomalyID) REFERENCES FinancialAnomalies(anomalyID)
);
CREATE TABLE IF NOT EXISTS Category (
  categoryID INTEGER PRIMARY KEY AUTOINCREMENT,
  categoryName TEXT NOT NULL,
  description TEXT,
  parentID INTEGER,
  isActive INTEGER DEFAULT 1,
  FOREIGN KEY (parentID) REFERENCES Category(categoryID) ON DELETE SET NULL
);
CREATE TABLE IF NOT EXISTS CustomerPreferences (
  preferenceID INTEGER PRIMARY KEY AUTOINCREMENT,
  customerID INTEGER NOT NULL,
  preferredCategories TEXT,
  notificationSettings TEXT,
  deliveryInstructions TEXT,
  FOREIGN KEY (customerID) REFERENCES CustomerRegistration(customerID) ON DELETE CASCADE
);
CREATE TABLE IF NOT EXISTS CustomerRegistration (
  customerID INTEGER PRIMARY KEY AUTOINCREMENT,
  name TEXT NOT NULL,
  email TEXT UNIQUE NOT NULL,
  contactNumber TEXT,
  deliveryAddress TEXT,
  customerType TEXT DEFAULT 'Individual',
  idCardImage TEXT,
  status TEXT DEFAULT 'active',
  registeredAt TEXT DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS CustomerUpdate (
  updateID INTEGER PRIMARY KEY AUTOINCREMENT,
  adminID INTEGER,
  customerID INTEGER,
  updatedField TEXT,
  oldValue TEXT,
  newValue TEXT,
  updateDate TEXT DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (adminID) REFERENCES AdminUser(adminID) ON DELETE SET NULL,
  FOREIGN KEY (customerID) REFERENCES CustomerRegistration(customerID) ON DELETE CASCADE
);
CREATE TABLE IF NOT EXISTS Delivery (
  deliveryID INTEGER PRIMARY KEY AUTOINCREMENT,
  orderID INTEGER NOT NULL,
  customerAddress TEXT,
  orderStatus TEXT DEFAULT 'Pending',
  orderDate TEXT,
  numOfItems INTEGER DEFAULT 1,
  driverID INTEGER,
  warehouseID INTEGER,
  FOREIGN KEY (orderID) REFERENCES "Order"(orderID) ON DELETE CASCADE,
  FOREIGN KEY (driverID) REFERENCES Driver(driverID) ON DELETE SET NULL,
  FOREIGN KEY (warehouseID) REFERENCES Warehouse(warehouseID) ON DELETE SET NULL
);
CREATE TABLE IF NOT EXISTS DeliveryLog (
  logID INTEGER PRIMARY KEY AUTOINCREMENT,
  deliveryID INTEGER NOT NULL,
  driverID INTEGER,
  timeDelivered TEXT,
  statusChange TEXT,
  logDate TEXT DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (deliveryID) REFERENCES Delivery(deliveryID) ON DELETE CASCADE,
  FOREIGN KEY (driverID) REFERENCES Driver(driverID) ON DELETE SET NULL
);
CREATE TABLE IF NOT EXISTS Driver (
  driverID INTEGER PRIMARY KEY AUTOINCREMENT,
  licenceNumber TEXT,
  phoneNum TEXT,
  email TEXT,
  driverName TEXT
);
CREATE TABLE IF NOT EXISTS FUser (
  userID INTEGER PRIMARY KEY AUTOINCREMENT,
  email TEXT UNIQUE NOT NULL,
  username TEXT UNIQUE NOT NULL,
  passwordHash TEXT NOT NULL,
  role TEXT NOT NULL,
  firstName TEXT,
  lastName TEXT,
  phone TEXT,
  isActive INTEGER DEFAULT 1,
  lastLogin TEXT,
  createdAt TEXT DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS FinancialAnomalies (
  anomalyID INTEGER PRIMARY KEY AUTOINCREMENT,
  anomalyType TEXT,
  description TEXT,
  severity TEXT,
  detectionRule TEXT,
  alertDate TEXT DEFAULT CURRENT_TIMESTAMP,
  isResolved INTEGER DEFAULT 0,
  resolvedByUserID INTEGER,
  affectedCustomerFK INTEGER,
  affectedOrderFK INTEGER,
  affectedProductFK INTEGER,
  FOREIGN KEY (resolvedByUserID) REFERENCES FUser(userID),
  FOREIGN KEY (affectedCustomerFK) REFERENCES CustomerRegistration(customerID),
  FOREIGN KEY (affectedOrderFK) REFERENCES "Order"(orderID),
  FOREIGN KEY (affectedProductFK) REFERENCES Product(productID)
);
CREATE TABLE IF NOT EXISTS InventoryRecord (
  inventoryID INTEGER PRIMARY KEY AUTOINCREMENT,
  warehouseID INTEGER NOT NULL,
  productID INTEGER NOT NULL,
  quantityOnHand INTEGER DEFAULT 0,
  minStockThreshold INTEGER DEFAULT 0,
  lastRestockDate TEXT,
  reorderQuantity INTEGER DEFAULT 0,
  lowStockFlag INTEGER DEFAULT 0,
  UNIQUE (warehouseID, productID),
  FOREIGN KEY (warehouseID) REFERENCES Warehouse(warehouseID) ON DELETE CASCADE,
  FOREIGN KEY (productID) REFERENCES Product(productID)
);
CREATE TABLE IF NOT EXISTS LoginCredentials (
  customerID INTEGER PRIMARY KEY,
  passwordHash TEXT NOT NULL,
  FOREIGN KEY (customerID) REFERENCES CustomerRegistration(customerID) ON DELETE CASCADE
);
CREATE TABLE IF NOT EXISTS "Order" (
  orderID INTEGER PRIMARY KEY AUTOINCREMENT,
  customerID INTEGER NOT NULL,
  orderDate TEXT DEFAULT CURRENT_TIMESTAMP,
  totalAmount REAL NOT NULL DEFAULT 0.00,
  status TEXT DEFAULT 'Processing',
  FOREIGN KEY (customerID) REFERENCES CustomerRegistration(customerID)
);
CREATE TABLE IF NOT EXISTS OrderItem (
  orderItemID INTEGER PRIMARY KEY AUTOINCREMENT,
  orderID INTEGER NOT NULL,
  productID INTEGER NOT NULL,
  quantity INTEGER DEFAULT 1,
  unitPrice REAL DEFAULT 0.00,
  FOREIGN KEY (orderID) REFERENCES "Order"(orderID) ON DELETE CASCADE,
  FOREIGN KEY (productID) REFERENCES Product(productID)
);
CREATE TABLE IF NOT EXISTS PasswordResetToken (
    tokenID INTEGER PRIMARY KEY AUTOINCREMENT,
    userID INTEGER NOT NULL,
    token TEXT NOT NULL UNIQUE,
    expiryTime TEXT NOT NULL,
    isUsed INTEGER DEFAULT 0,
    createdAt TEXT DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (userID) REFERENCES FUser(userID) ON DELETE CASCADE
);
CREATE TABLE IF NOT EXISTS Payment (
  paymentID INTEGER PRIMARY KEY AUTOINCREMENT,
  orderID INTEGER NOT NULL,
  amountPaid REAL NOT NULL,
  currency TEXT DEFAULT 'GBP',
  paymentMethod TEXT,
  paymentStatus TEXT DEFAULT 'PENDING',
  transactionRef TEXT UNIQUE,
  paymentDate TEXT DEFAULT CURRENT_TIMESTAMP,
  notes TEXT,
  createdAt TEXT DEFAULT CURRENT_TIMESTAMP,
  updatedAt TEXT DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (orderID) REFERENCES "Order"(orderID)
);
CREATE TABLE IF NOT EXISTS Product (
  productID INTEGER PRIMARY KEY AUTOINCREMENT,
  name TEXT NOT NULL,
  description TEXT,
  price REAL NOT NULL DEFAULT 0.00,
  stock INTEGER NOT NULL DEFAULT 0,
  status TEXT DEFAULT 'active',
  categoryID INTEGER,
  createdAt TEXT DEFAULT CURRENT_TIMESTAMP,
  updatedAt TEXT DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (categoryID) REFERENCES Category(categoryID) ON DELETE SET NULL
);
CREATE TABLE IF NOT EXISTS ProductImage (
  imageID INTEGER PRIMARY KEY AUTOINCREMENT,
  productID INTEGER NOT NULL,
  imageURL TEXT NOT NULL,
  fileType TEXT,
  sizeKB INTEGER,
  isPrimary INTEGER DEFAULT 0,
  FOREIGN KEY (productID) REFERENCES Product(productID) ON DELETE CASCADE
);
CREATE TABLE IF NOT EXISTS ProductValidation (
  validationID INTEGER PRIMARY KEY AUTOINCREMENT,
  productID INTEGER NOT NULL,
  validatedBy TEXT,
  validationDate TEXT,
  isValid INTEGER,
  validationMessage TEXT,
  FOREIGN KEY (productID) REFERENCES Product(productID) ON DELETE CASCADE
);
CREATE TABLE IF NOT EXISTS Refund (
  refundID INTEGER PRIMARY KEY AUTOINCREMENT,
  orderID INTEGER NOT NULL,
  orderItemID INTEGER,
  productID INTEGER,
  refundAmount REAL NOT NULL,
  refundDate TEXT DEFAULT CURRENT_TIMESTAMP,
  reason TEXT,
  status TEXT DEFAULT 'REQUESTED',
  processedBy INTEGER,
  createdAt TEXT DEFAULT CURRENT_TIMESTAMP,
  approvedAt TEXT,
  FOREIGN KEY (orderID) REFERENCES "Order"(orderID),
  FOREIGN KEY (orderItemID) REFERENCES OrderItem(orderItemID),
  FOREIGN KEY (productID) REFERENCES Product(productID),
  FOREIGN KEY (processedBy) REFERENCES FUser(userID)
);
CREATE TABLE IF NOT EXISTS RestockRequest (
  requestID INTEGER PRIMARY KEY AUTOINCREMENT,
  warehouseID INTEGER NOT NULL,
  productID INTEGER NOT NULL,
  requestedQty INTEGER NOT NULL,
  requestedBy INTEGER,
  status TEXT DEFAULT 'Pending',
  requestDate TEXT DEFAULT CURRENT_TIMESTAMP,
  fulfilledDate TEXT,
  FOREIGN KEY (warehouseID) REFERENCES Warehouse(warehouseID) ON DELETE CASCADE,
  FOREIGN KEY (productID) REFERENCES Product(productID),
  FOREIGN KEY (requestedBy) REFERENCES WarehouseStaff(staffID) ON DELETE SET NULL
);
CREATE TABLE IF NOT EXISTS Review (
  reviewID INTEGER PRIMARY KEY AUTOINCREMENT,
  rating INTEGER CHECK (rating BETWEEN 1 AND 5),
  reviewText TEXT,
  reviewDate TEXT DEFAULT CURRENT_DATE,
  isReported INTEGER DEFAULT 0,
  customerID INTEGER NOT NULL,
  productID INTEGER NOT NULL,
  UNIQUE (customerID, productID),
  FOREIGN KEY (customerID) REFERENCES CustomerRegistration(customerID) ON DELETE CASCADE,
  FOREIGN KEY (productID) REFERENCES Product(productID) ON DELETE CASCADE
);
CREATE TABLE IF NOT EXISTS StockMovement (
  movementID INTEGER PRIMARY KEY AUTOINCREMENT,
  inventoryID INTEGER NOT NULL,
  fromWarehouseID INTEGER,
  toWarehouseID INTEGER,
  quantityChanged INTEGER NOT NULL,
  movementType TEXT,
  movementDate TEXT DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (inventoryID) REFERENCES InventoryRecord(inventoryID) ON DELETE CASCADE,
  FOREIGN KEY (fromWarehouseID) REFERENCES Warehouse(warehouseID) ON DELETE SET NULL,
  FOREIGN KEY (toWarehouseID) REFERENCES Warehouse(warehouseID) ON DELETE SET NULL
);
CREATE TABLE IF NOT EXISTS Warehouse (
  warehouseID INTEGER PRIMARY KEY AUTOINCREMENT,
  warehouseName TEXT NOT NULL,
  location TEXT NOT NULL,
  contactEmail TEXT,
  capacityLimit INTEGER
, warehouseCode TEXT, productLine TEXT DEFAULT 'General');
CREATE TABLE IF NOT EXISTS WarehouseAuditLog (
  auditID INTEGER PRIMARY KEY AUTOINCREMENT,
  warehouseID INTEGER,
  performedBy INTEGER,
  actionType TEXT,
  description TEXT,
  actionDate TEXT DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (warehouseID) REFERENCES Warehouse(warehouseID) ON DELETE SET NULL,
  FOREIGN KEY (performedBy) REFERENCES WarehouseStaff(staffID) ON DELETE SET NULL
);
CREATE TABLE IF NOT EXISTS WarehouseStaff (
  staffID INTEGER PRIMARY KEY AUTOINCREMENT,
  warehouseID INTEGER NOT NULL,
  name TEXT NOT NULL,
  email TEXT UNIQUE NOT NULL CHECK(email GLOB '[A-Za-z]*@raez.org.uk'),
  passwordHash TEXT NOT NULL,
  role TEXT DEFAULT 'Staff',
  phone TEXT,
  isActive INTEGER DEFAULT 1,
  createdAt TEXT DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (warehouseID) REFERENCES Warehouse(warehouseID) ON DELETE CASCADE
);
CREATE TABLE IF NOT EXISTS WarehouseUser (
  userID INTEGER PRIMARY KEY AUTOINCREMENT,
  name TEXT NOT NULL,
  email TEXT UNIQUE NOT NULL,
  passwordHash TEXT NOT NULL,
  isActive INTEGER DEFAULT 1,
  createdAt TEXT DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS role_permissions (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    role TEXT NOT NULL,
    action TEXT NOT NULL,
    UNIQUE (role, action)
);
INSERT INTO "CustomerRegistration" ("customerID","name","email","contactNumber","deliveryAddress","customerType","idCardImage","status","registeredAt") VALUES (1,'Demo Customer','demo@gmail.com','07000000000',NULL,'Individual',NULL,'active','2026-03-16 16:37:07');
INSERT INTO "Delivery" ("deliveryID","orderID","customerAddress","orderStatus","orderDate","numOfItems","driverID","warehouseID") VALUES (1,1,'123 High Street, London','Delivered','2026-03-16',3,1,1),
 (2,2,'45 Baker Street, Manchester','Delivered','2026-03-16',5,2,2),
 (3,3,'78 Park Lane, Birmingham','Delivered','2026-03-16',2,3,3),
 (4,1,'123 High Street, London','Delivered','2026-03-16',3,1,1),
 (5,2,'45 Baker Street, Manchester','Delivered','2026-03-16',5,2,2),
 (6,3,'78 Park Lane, Birmingham','Delivered','2026-03-16',2,3,3),
 (7,1,'123 High Street, London','Rejected','2026-03-16',3,1,1),
 (8,2,'45 Baker Street, Manchester','Rejected','2026-03-16',5,2,2),
 (9,3,'78 Park Lane, Birmingham','Rejected','2026-03-16',2,3,3),
 (10,1,'123 High Street, London','Delivered','2026-03-16',3,1,1),
 (11,2,'45 Baker Street, Manchester','Delivered','2026-03-16',5,2,2),
 (12,3,'78 Park Lane, Birmingham','Rejected','2026-03-16',2,3,3),
 (13,1,'123 High Street, London','Rejected','2026-03-16',3,1,1),
 (14,2,'45 Baker Street, Manchester','Rejected','2026-03-16',5,2,2),
 (15,3,'78 Park Lane, Birmingham','Delivered','2026-03-16',2,3,3),
 (16,1,'123 High Street, London','Rejected','2026-03-16',3,1,1),
 (17,2,'45 Baker Street, Manchester','Delivered','2026-03-16',5,2,2),
 (18,3,'78 Park Lane, Birmingham','Delivered','2026-03-16',2,3,3),
 (19,1,'123 High Street, London','Delivered','2026-03-16',3,1,1),
 (20,2,'45 Baker Street, Manchester','Delivered','2026-03-16',5,2,2),
 (21,3,'78 Park Lane, Birmingham','Delivered','2026-03-16',2,3,3),
 (22,1,'123 High Street, London','Pending','2026-03-16',3,1,1),
 (23,2,'45 Baker Street, Manchester','Rejected','2026-03-16',5,2,2),
 (24,3,'78 Park Lane, Birmingham','Delivered','2026-03-16',2,3,3),
 (25,1,'123 High Street, London','Pending','2026-03-17',3,1,1),
 (26,2,'45 Baker Street, Manchester','Delivered','2026-03-17',5,2,2),
 (27,3,'78 Park Lane, Birmingham','Delivered','2026-03-17',2,3,3),
 (28,1,'123 High Street, London','Pending','2026-03-20',3,1,1),
 (29,2,'45 Baker Street, Manchester','Pending','2026-03-20',5,2,2),
 (30,3,'78 Park Lane, Birmingham','Delivered','2026-03-20',2,3,3),
 (31,1,'123 High Street, London','Pending','2026-03-21',3,1,1),
 (32,2,'45 Baker Street, Manchester','Pending','2026-03-21',5,2,2),
 (33,3,'78 Park Lane, Birmingham','Delivered','2026-03-21',2,3,3);
INSERT INTO "Driver" ("driverID","licenceNumber","phoneNum","email","driverName") VALUES (1,'DL-001','07111111111','john.driver@raez.org.uk','John Smith'),
 (2,'DL-002','07222222222','sara.driver@raez.org.uk','Sara Jones'),
 (3,'DL-003','07333333333','mike.driver@raez.org.uk','Mike Brown');
INSERT INTO "InventoryRecord" ("inventoryID","warehouseID","productID","quantityOnHand","minStockThreshold","lastRestockDate","reorderQuantity","lowStockFlag") VALUES (5,1,8,34,10,NULL,20,0),
 (6,1,9,5,8,NULL,15,0),
 (7,1,10,3,5,NULL,12,0),
 (8,2,11,31,10,NULL,25,0),
 (9,2,12,80,150,NULL,300,0),
 (10,3,13,23,12,NULL,20,0),
 (11,3,14,8,15,NULL,25,0),
 (12,3,15,4,10,NULL,15,0),
 (13,1,16,8,15,NULL,20,0),
 (14,1,17,6,12,NULL,18,0),
 (15,1,12,500,0,NULL,0,0),
 (16,12,18,1400,500,'2026-03-21',50,0),
 (17,3,12,654,0,NULL,0,0),
 (18,2,18,2000,0,NULL,0,0);
INSERT INTO "Order" ("orderID","customerID","orderDate","totalAmount","status") VALUES (1,1,'2026-03-16 16:37:07',150.0,'Processing'),
 (2,1,'2026-03-16 16:37:07',299.99,'Processing'),
 (3,1,'2026-03-16 16:37:07',89.5,'Processing');
INSERT INTO "Product" ("productID","name","description","price","stock","status","categoryID","createdAt","updatedAt") VALUES (8,'Robot Arm Type A','Robotics Part',299.99,25,'active',NULL,'2026-03-16 00:26:58','2026-03-16 00:26:58'),
 (9,'Robot Arm Type B','Robotics Part',349.99,5,'active',NULL,'2026-03-16 00:26:58','2026-03-16 00:26:58'),
 (10,'LIDAR Sensor Pack','Robotics Part',199.99,3,'active',NULL,'2026-03-16 00:26:58','2026-03-16 00:26:58'),
 (11,'Microcontroller Unit v2','Automation',49.99,6,'active',NULL,'2026-03-16 00:26:58','2026-03-16 00:26:58'),
 (12,'Pneumatic Actuator','Automation',89.99,780,'active',NULL,'2026-03-16 00:26:58','2026-03-16 00:26:58'),
 (13,'Gyroscope Module','Mixed Robotics',29.99,7,'active',NULL,'2026-03-16 00:26:58','2026-03-16 00:26:58'),
 (14,'Accelerometer Sensor','Mixed Robotics',24.99,8,'active',NULL,'2026-03-16 00:26:58','2026-03-16 00:26:58'),
 (15,'Camera Module HD','Mixed Robotics',79.99,4,'active',NULL,'2026-03-16 00:26:58','2026-03-16 00:26:58'),
 (16,'Proximity Sensor IR','Sensors',19.99,8,'active',NULL,'2026-03-16 00:26:58','2026-03-16 00:26:58'),
 (17,'Temperature Sensor Kit','Sensors',14.99,6,'active',NULL,'2026-03-16 00:26:58','2026-03-16 00:26:58'),
 (18,'Robotic Legs',NULL,0.0,1400,'active',NULL,'2026-03-21 04:18:14','2026-03-21 04:18:14');
INSERT INTO "RestockRequest" ("requestID","warehouseID","productID","requestedQty","requestedBy","status","requestDate","fulfilledDate") VALUES (1,1,1,50,1,'Pending','2026-03-14 16:33:55',NULL),
 (2,2,1,40,2,'Pending','2026-03-14 16:33:55',NULL);
INSERT INTO "Warehouse" ("warehouseID","warehouseName","location","contactEmail","capacityLimit","warehouseCode","productLine") VALUES (1,'Central Warehouse','London','',3000,'WH-001','Robotics Parts'),
 (2,'North Warehouse','Manchester','north@raez.org.uk',3000,'WH-002','Automation Equipment'),
 (3,'South Warehouse','Birmingham','',3300,'WH-003','Mixed Robotics Items'),
 (12,'Uxbridge Warehouse','Uxbridge','',3783,'WH-004','General');
INSERT INTO "WarehouseAuditLog" ("auditID","warehouseID","performedBy","actionType","description","actionDate") VALUES (1,1,1,'WAREHOUSE_CREATED','Central warehouse created','2026-03-14 16:33:55'),
 (2,1,2,'RESTOCK_REQUEST','Requested restock for product','2026-03-14 16:33:55'),
 (3,2,2,'TRANSFER','Stock moved between warehouses','2026-03-14 16:33:55');
INSERT INTO "WarehouseStaff" ("staffID","warehouseID","name","email","passwordHash","role","phone","isActive","createdAt") VALUES (1,1,'Admin','admin@raez.org.uk','admin123','Admin','07000000001',1,'2026-03-14 16:33:55'),
 (2,1,'Manager','manager@raez.org.uk','manager123','Manager','07000000002',1,'2026-03-14 16:33:55'),
 (3,2,'Staff Member','staff@raez.org.uk','staff123','Staff','07000000003',1,'2026-03-14 16:33:55');
INSERT INTO "WarehouseUser" ("userID","name","email","passwordHash","isActive","createdAt") VALUES (1,'Test User','testuser@gmail.com','user123',1,'2026-03-15 23:40:01'),
 (2,'Jane Smith','jane.smith@gmail.com','jane123',1,'2026-03-15 23:40:01'),
 (3,'John Doe','johndoe@outlook.com','john123',1,'2026-03-15 23:40:01');
COMMIT;
