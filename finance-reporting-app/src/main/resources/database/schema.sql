BEGIN TRANSACTION;
CREATE TABLE IF NOT EXISTS AdminUser (
  adminID INTEGER PRIMARY KEY AUTOINCREMENT,
  name    TEXT,
  email   TEXT UNIQUE
);
CREATE TABLE IF NOT EXISTS Alert (
  alertID         INTEGER PRIMARY KEY AUTOINCREMENT,
  alertType       TEXT,
  severity        TEXT,
  message         TEXT,
  createdAt       TEXT DEFAULT CURRENT_TIMESTAMP,
  entityType      TEXT,
  entityID        INTEGER,
  isResolved      INTEGER DEFAULT 0,
  resolvedBy      INTEGER,
  resolvedAt      TEXT,
  sourceAnomalyID INTEGER,
  FOREIGN KEY (resolvedBy)      REFERENCES FUser(userID),
  FOREIGN KEY (sourceAnomalyID) REFERENCES FinancialAnomalies(anomalyID)
);
CREATE TABLE IF NOT EXISTS Category (
  categoryID   INTEGER PRIMARY KEY AUTOINCREMENT,
  categoryName TEXT NOT NULL,
  description  TEXT,
  parentID     INTEGER,
  isActive     INTEGER DEFAULT 1,
  FOREIGN KEY (parentID) REFERENCES Category(categoryID) ON DELETE SET NULL
);
CREATE TABLE IF NOT EXISTS CustomerPreferences (
  preferenceID          INTEGER PRIMARY KEY AUTOINCREMENT,
  customerID            INTEGER NOT NULL,
  preferredCategories   TEXT,
  notificationSettings  TEXT,
  deliveryInstructions  TEXT,
  FOREIGN KEY (customerID) REFERENCES CustomerRegistration(customerID) ON DELETE CASCADE
);
CREATE TABLE IF NOT EXISTS CustomerRegistration (
  customerID      INTEGER PRIMARY KEY AUTOINCREMENT,
  name            TEXT    NOT NULL,
  email           TEXT    UNIQUE NOT NULL,
  contactNumber   TEXT,
  deliveryAddress TEXT,
  customerType    TEXT    DEFAULT 'Individual',
  idCardImage     TEXT,
  status          TEXT    DEFAULT 'active',
  registeredAt    TEXT    DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS CustomerUpdate (
  updateID     INTEGER PRIMARY KEY AUTOINCREMENT,
  adminID      INTEGER,
  customerID   INTEGER,
  updatedField TEXT,
  oldValue     TEXT,
  newValue     TEXT,
  updateDate   TEXT DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (adminID)    REFERENCES AdminUser(adminID)              ON DELETE SET NULL,
  FOREIGN KEY (customerID) REFERENCES CustomerRegistration(customerID) ON DELETE CASCADE
);
CREATE TABLE IF NOT EXISTS Delivery (
  deliveryID      INTEGER PRIMARY KEY AUTOINCREMENT,
  orderID         INTEGER NOT NULL,
  customerAddress TEXT,
  orderStatus     TEXT    DEFAULT 'Pending',
  orderDate       TEXT,
  numOfItems      INTEGER DEFAULT 1,
  driverID        INTEGER,
  warehouseID     INTEGER,
  FOREIGN KEY (orderID)     REFERENCES "Order"(orderID)       ON DELETE CASCADE,
  FOREIGN KEY (driverID)    REFERENCES Driver(driverID)        ON DELETE SET NULL,
  FOREIGN KEY (warehouseID) REFERENCES Warehouse(warehouseID) ON DELETE SET NULL
);
CREATE TABLE IF NOT EXISTS DeliveryLog (
  logID        INTEGER PRIMARY KEY AUTOINCREMENT,
  deliveryID   INTEGER NOT NULL,
  driverID     INTEGER,
  timeDelivered TEXT,
  statusChange TEXT,
  logDate      TEXT DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (deliveryID) REFERENCES Delivery(deliveryID) ON DELETE CASCADE,
  FOREIGN KEY (driverID)   REFERENCES Driver(driverID)     ON DELETE SET NULL
);
CREATE TABLE IF NOT EXISTS Driver (
  driverID      INTEGER PRIMARY KEY AUTOINCREMENT,
  licenceNumber TEXT,
  phoneNum      TEXT,
  email         TEXT,
  driverName    TEXT
);
CREATE TABLE IF NOT EXISTS FUser (
  userID       INTEGER PRIMARY KEY AUTOINCREMENT,
  email        TEXT    UNIQUE NOT NULL,
  username     TEXT    UNIQUE NOT NULL,
  passwordHash TEXT    NOT NULL,
  role         TEXT    NOT NULL,
  firstName    TEXT,
  lastName     TEXT,
  phone        TEXT,
  isActive     INTEGER DEFAULT 1,
  lastLogin    TEXT,
  createdAt    TEXT    DEFAULT CURRENT_TIMESTAMP
, staffID TEXT, addressLine1 TEXT, addressLine2 TEXT, addressLine3 TEXT);
CREATE TABLE IF NOT EXISTS FinancialAnomalies (
  anomalyID           INTEGER PRIMARY KEY AUTOINCREMENT,
  anomalyType         TEXT,
  description         TEXT,
  severity            TEXT,
  detectionRule       TEXT,
  alertDate           TEXT DEFAULT CURRENT_TIMESTAMP,
  isResolved          INTEGER DEFAULT 0,
  resolvedByUserID    INTEGER,
  affectedCustomerFK  INTEGER,
  affectedOrderFK     INTEGER,
  affectedProductFK   INTEGER,
  FOREIGN KEY (resolvedByUserID)   REFERENCES FUser(userID),
  FOREIGN KEY (affectedCustomerFK) REFERENCES CustomerRegistration(customerID),
  FOREIGN KEY (affectedOrderFK)    REFERENCES "Order"(orderID),
  FOREIGN KEY (affectedProductFK)  REFERENCES Product(productID)
);
CREATE TABLE IF NOT EXISTS GlobalSettings (
  key   TEXT PRIMARY KEY,
  value TEXT
);
CREATE TABLE IF NOT EXISTS InventoryRecord (
  inventoryID        INTEGER PRIMARY KEY AUTOINCREMENT,
  warehouseID        INTEGER NOT NULL,
  productID          INTEGER NOT NULL,
  quantityOnHand     INTEGER DEFAULT 0,
  minStockThreshold  INTEGER DEFAULT 0,
  lastRestockDate    TEXT,
  reorderQuantity    INTEGER DEFAULT 0,
  lowStockFlag       INTEGER DEFAULT 0, supplierID INTEGER, unitCost REAL DEFAULT 0, isActive INTEGER DEFAULT 1,
  UNIQUE (warehouseID, productID),
  FOREIGN KEY (warehouseID) REFERENCES Warehouse(warehouseID)  ON DELETE CASCADE,
  FOREIGN KEY (productID)   REFERENCES Product(productID)
);
CREATE TABLE IF NOT EXISTS Invoice (
  invoiceID     INTEGER PRIMARY KEY AUTOINCREMENT,
  orderID       INTEGER,                         -- nullable for standalone invoices
  customerID    INTEGER NOT NULL,                -- ← ADDED for direct customer link
  paymentID     INTEGER,
  invoiceNumber TEXT    UNIQUE NOT NULL,
  status        TEXT    NOT NULL DEFAULT 'PENDING'
                CHECK (status IN ('PENDING','PAID','OVERDUE','PARTIAL','CANCELLED')),
  subtotal      REAL    NOT NULL DEFAULT 0,
  vatAmount     REAL    NOT NULL DEFAULT 0,
  totalAmount   REAL    NOT NULL,
  currency      TEXT    DEFAULT 'GBP',
  issuedAt      TEXT    DEFAULT CURRENT_TIMESTAMP,
  dueDate       TEXT,
  paidAt        TEXT,
  notes         TEXT,
  createdAt     TEXT    DEFAULT CURRENT_TIMESTAMP,
  updatedAt     TEXT    DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (orderID)    REFERENCES "Order"(orderID)                   ON DELETE SET NULL,
  FOREIGN KEY (customerID) REFERENCES CustomerRegistration(customerID)   ON DELETE CASCADE,
  FOREIGN KEY (paymentID)  REFERENCES Payment(paymentID)                 ON DELETE SET NULL
);
CREATE TABLE IF NOT EXISTS LoginCredentials (
  customerID   INTEGER PRIMARY KEY,
  passwordHash TEXT NOT NULL,
  FOREIGN KEY (customerID) REFERENCES CustomerRegistration(customerID) ON DELETE CASCADE
);
CREATE TABLE IF NOT EXISTS "Order" (
  orderID     INTEGER PRIMARY KEY AUTOINCREMENT,
  customerID  INTEGER NOT NULL,
  orderDate   TEXT    DEFAULT CURRENT_TIMESTAMP,
  totalAmount REAL    NOT NULL DEFAULT 0.00,
  status      TEXT    DEFAULT 'Processing',
  FOREIGN KEY (customerID) REFERENCES CustomerRegistration(customerID)
);
CREATE TABLE IF NOT EXISTS OrderItem (
  orderItemID INTEGER PRIMARY KEY AUTOINCREMENT,
  orderID     INTEGER NOT NULL,
  productID   INTEGER NOT NULL,
  quantity    INTEGER DEFAULT 1,
  unitPrice   REAL    DEFAULT 0.00,
  FOREIGN KEY (orderID)   REFERENCES "Order"(orderID)   ON DELETE CASCADE,
  FOREIGN KEY (productID) REFERENCES Product(productID)
);
CREATE TABLE IF NOT EXISTS PasswordResetToken (
  tokenID    INTEGER PRIMARY KEY AUTOINCREMENT,
  userID     INTEGER NOT NULL,
  token      TEXT    NOT NULL UNIQUE,
  expiryTime TEXT    NOT NULL,
  isUsed     INTEGER DEFAULT 0,
  createdAt  TEXT    DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (userID) REFERENCES FUser(userID) ON DELETE CASCADE
);
CREATE TABLE IF NOT EXISTS Payment (
  paymentID      INTEGER PRIMARY KEY AUTOINCREMENT,
  orderID        INTEGER NOT NULL,
  amountPaid     REAL    NOT NULL,
  currency       TEXT    DEFAULT 'GBP',
  paymentMethod  TEXT,
  paymentStatus  TEXT    DEFAULT 'PENDING',
  transactionRef TEXT    UNIQUE,
  paymentDate    TEXT    DEFAULT CURRENT_TIMESTAMP,
  notes          TEXT,
  createdAt      TEXT    DEFAULT CURRENT_TIMESTAMP,
  updatedAt      TEXT    DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (orderID) REFERENCES "Order"(orderID)
);
CREATE TABLE IF NOT EXISTS Product (
  productID   INTEGER PRIMARY KEY AUTOINCREMENT,
  name        TEXT    NOT NULL,
  description TEXT,
  price       REAL    NOT NULL DEFAULT 0.00,
  unitCost    REAL    NOT NULL DEFAULT 0.00,   -- ← ADDED (was missing)
  stock       INTEGER NOT NULL DEFAULT 0,
  status      TEXT    DEFAULT 'active',
  categoryID  INTEGER,
  createdAt   TEXT    DEFAULT CURRENT_TIMESTAMP,
  updatedAt   TEXT    DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (categoryID) REFERENCES Category(categoryID) ON DELETE SET NULL
);
CREATE TABLE IF NOT EXISTS ProductImage (
  imageID   INTEGER PRIMARY KEY AUTOINCREMENT,
  productID INTEGER NOT NULL,
  imageURL  TEXT    NOT NULL,
  fileType  TEXT,
  sizeKB    INTEGER,
  isPrimary INTEGER DEFAULT 0,
  FOREIGN KEY (productID) REFERENCES Product(productID) ON DELETE CASCADE
);
CREATE TABLE IF NOT EXISTS ProductValidation (
  validationID      INTEGER PRIMARY KEY AUTOINCREMENT,
  productID         INTEGER NOT NULL,
  validatedBy       TEXT,
  validationDate    TEXT,
  isValid           INTEGER,
  validationMessage TEXT,
  FOREIGN KEY (productID) REFERENCES Product(productID) ON DELETE CASCADE
);
CREATE TABLE IF NOT EXISTS Refund (
  refundID    INTEGER PRIMARY KEY AUTOINCREMENT,
  orderID     INTEGER NOT NULL,
  orderItemID INTEGER,
  productID   INTEGER,
  refundAmount REAL   NOT NULL,
  refundDate  TEXT    DEFAULT CURRENT_TIMESTAMP,
  reason      TEXT,
  status      TEXT    DEFAULT 'REQUESTED',
  processedBy INTEGER,
  createdAt   TEXT    DEFAULT CURRENT_TIMESTAMP,
  approvedAt  TEXT,
  FOREIGN KEY (orderID)     REFERENCES "Order"(orderID),
  FOREIGN KEY (orderItemID) REFERENCES OrderItem(orderItemID),
  FOREIGN KEY (productID)   REFERENCES Product(productID),
  FOREIGN KEY (processedBy) REFERENCES FUser(userID)
);
CREATE TABLE IF NOT EXISTS Review (
  reviewID   INTEGER PRIMARY KEY AUTOINCREMENT,
  rating     INTEGER CHECK (rating BETWEEN 1 AND 5),
  reviewText TEXT,
  reviewDate TEXT DEFAULT CURRENT_DATE,
  isReported INTEGER DEFAULT 0,
  customerID INTEGER NOT NULL,
  productID  INTEGER NOT NULL,
  UNIQUE (customerID, productID),
  FOREIGN KEY (customerID) REFERENCES CustomerRegistration(customerID) ON DELETE CASCADE,
  FOREIGN KEY (productID)  REFERENCES Product(productID)               ON DELETE CASCADE
);
CREATE TABLE IF NOT EXISTS StockMovement (
  movementID      INTEGER PRIMARY KEY AUTOINCREMENT,
  inventoryID     INTEGER NOT NULL,
  fromWarehouseID INTEGER,
  toWarehouseID   INTEGER,
  quantityChanged INTEGER NOT NULL,
  movementType    TEXT,
  movementDate    TEXT,
  FOREIGN KEY (inventoryID)     REFERENCES InventoryRecord(inventoryID) ON DELETE CASCADE,
  FOREIGN KEY (fromWarehouseID) REFERENCES Warehouse(warehouseID)       ON DELETE SET NULL,
  FOREIGN KEY (toWarehouseID)   REFERENCES Warehouse(warehouseID)       ON DELETE SET NULL
);
CREATE TABLE IF NOT EXISTS Supplier (
  supplierID       INTEGER PRIMARY KEY AUTOINCREMENT,
  name             TEXT NOT NULL,
  contact          TEXT,
  email            TEXT,
  avgLeadDays      REAL DEFAULT 5,
  reliabilityScore REAL DEFAULT 0.85
);
CREATE TABLE IF NOT EXISTS SupplierOrder (
  supplierOrderID  INTEGER PRIMARY KEY AUTOINCREMENT,
  supplierID       INTEGER NOT NULL,
  productID        INTEGER NOT NULL,
  warehouseID      INTEGER NOT NULL,
  quantity         INTEGER NOT NULL DEFAULT 1,
  unitCostAtOrder  REAL    NOT NULL DEFAULT 0.00,
  totalCost        REAL    GENERATED ALWAYS AS (quantity * unitCostAtOrder) VIRTUAL,
  status           TEXT    NOT NULL DEFAULT 'ORDERED'
                   CHECK (status IN ('ORDERED','SHIPPED','DELIVERED','CANCELLED')),
  orderedAt        TEXT    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  expectedAt       TEXT,
  deliveredAt      TEXT,
  createdByUserID  INTEGER,
  notes            TEXT,
  FOREIGN KEY (supplierID)       REFERENCES Supplier(supplierID)         ON DELETE RESTRICT,
  FOREIGN KEY (productID)        REFERENCES Product(productID)            ON DELETE RESTRICT,
  FOREIGN KEY (warehouseID)      REFERENCES Warehouse(warehouseID)        ON DELETE RESTRICT,
  FOREIGN KEY (createdByUserID)  REFERENCES FUser(userID)                 ON DELETE SET NULL
);
CREATE TABLE IF NOT EXISTS SupplierProduct (
  supplierProductID INTEGER PRIMARY KEY AUTOINCREMENT,
  supplierID        INTEGER NOT NULL,
  productID         INTEGER NOT NULL,
  unitCostFromSupplier REAL NOT NULL DEFAULT 0.00,
  leadDays          INTEGER DEFAULT 7,
  isPreferred       INTEGER DEFAULT 0,   -- 1 = this supplier is the primary source
  lastOrderDate     TEXT,
  UNIQUE (supplierID, productID),
  FOREIGN KEY (supplierID) REFERENCES Supplier(supplierID)   ON DELETE CASCADE,
  FOREIGN KEY (productID)  REFERENCES Product(productID)     ON DELETE CASCADE
);
CREATE TABLE IF NOT EXISTS Warehouse (
  warehouseID   INTEGER PRIMARY KEY AUTOINCREMENT,
  warehouseName TEXT,
  location      TEXT,
  contactEmail  TEXT,
  capacityLimit INTEGER
);
CREATE TABLE IF NOT EXISTS alerts (id INTEGER PRIMARY KEY AUTOINCREMENT, severity TEXT, message TEXT, created_at TEXT DEFAULT CURRENT_TIMESTAMP, is_resolved INTEGER DEFAULT 0);
CREATE TABLE IF NOT EXISTS categories (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, description TEXT);
CREATE TABLE IF NOT EXISTS customers (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, email TEXT UNIQUE, customer_type TEXT, status TEXT DEFAULT 'active');
CREATE TABLE IF NOT EXISTS financial_anomalies (id INTEGER PRIMARY KEY AUTOINCREMENT, anomaly_type TEXT, description TEXT, severity TEXT, created_at TEXT DEFAULT CURRENT_TIMESTAMP, is_resolved INTEGER DEFAULT 0);
CREATE TABLE IF NOT EXISTS inventory (id INTEGER PRIMARY KEY AUTOINCREMENT, product_id INTEGER NOT NULL, supplier_id INTEGER, current_stock INTEGER DEFAULT 0, reorder_level INTEGER DEFAULT 0, unit_cost REAL DEFAULT 0, FOREIGN KEY(product_id) REFERENCES products(id), FOREIGN KEY(supplier_id) REFERENCES suppliers(id));
CREATE TABLE IF NOT EXISTS invoices (id INTEGER PRIMARY KEY AUTOINCREMENT, order_id INTEGER NOT NULL, invoice_number TEXT UNIQUE NOT NULL, status TEXT NOT NULL, total_amount REAL NOT NULL, vat_amount REAL DEFAULT 0, issued_at TEXT, due_date TEXT, paid_at TEXT, FOREIGN KEY(order_id) REFERENCES orders(id));
CREATE TABLE IF NOT EXISTS order_items (id INTEGER PRIMARY KEY AUTOINCREMENT, order_id INTEGER NOT NULL, product_id INTEGER NOT NULL, quantity INTEGER NOT NULL, unit_price REAL NOT NULL, FOREIGN KEY(order_id) REFERENCES orders(id), FOREIGN KEY(product_id) REFERENCES products(id));
CREATE TABLE IF NOT EXISTS orders (id INTEGER PRIMARY KEY AUTOINCREMENT, customer_id INTEGER NOT NULL, order_date TEXT NOT NULL, status TEXT NOT NULL, total_amount REAL NOT NULL, FOREIGN KEY(customer_id) REFERENCES customers(id));
CREATE TABLE IF NOT EXISTS password_reset_tokens (
  tokenID   INTEGER PRIMARY KEY AUTOINCREMENT,
  userID    INTEGER NOT NULL,
  token     TEXT    NOT NULL UNIQUE,
  expiresAt TEXT    NOT NULL,
  used      INTEGER NOT NULL DEFAULT 0,
  createdAt TEXT    NOT NULL DEFAULT (datetime('now')),
  FOREIGN KEY (userID) REFERENCES FUser(userID)
);
CREATE TABLE IF NOT EXISTS products (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, category_id INTEGER, sale_price REAL NOT NULL, unit_cost REAL DEFAULT 0, is_active INTEGER DEFAULT 1, FOREIGN KEY(category_id) REFERENCES categories(id));
CREATE TABLE IF NOT EXISTS refunds (id INTEGER PRIMARY KEY AUTOINCREMENT, order_id INTEGER NOT NULL, product_id INTEGER, refund_amount REAL NOT NULL, reason TEXT, status TEXT DEFAULT 'APPROVED', refund_date TEXT DEFAULT CURRENT_TIMESTAMP);
CREATE TABLE IF NOT EXISTS reviews (id INTEGER PRIMARY KEY AUTOINCREMENT, customer_id INTEGER NOT NULL, product_id INTEGER NOT NULL, rating INTEGER NOT NULL, review_text TEXT, created_at TEXT DEFAULT CURRENT_TIMESTAMP);
CREATE TABLE IF NOT EXISTS role_permissions (
  id     INTEGER PRIMARY KEY AUTOINCREMENT,
  role   TEXT NOT NULL,
  action TEXT NOT NULL,
  UNIQUE (role, action)
);
CREATE TABLE IF NOT EXISTS roles (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT UNIQUE NOT NULL);
CREATE TABLE IF NOT EXISTS settings (key TEXT PRIMARY KEY, value TEXT);
CREATE TABLE IF NOT EXISTS suppliers (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, email TEXT, contact TEXT);
CREATE TABLE IF NOT EXISTS users (id INTEGER PRIMARY KEY AUTOINCREMENT, email TEXT UNIQUE NOT NULL, username TEXT UNIQUE, password_hash TEXT NOT NULL, role_id INTEGER, is_active INTEGER DEFAULT 1, created_at TEXT DEFAULT CURRENT_TIMESTAMP, FOREIGN KEY(role_id) REFERENCES roles(id));
CREATE INDEX idx_customer_type     ON CustomerRegistration(customerType);
CREATE INDEX idx_inventory_product ON InventoryRecord(productID);
CREATE INDEX idx_invoice_customer ON Invoice(customerID);
CREATE INDEX idx_invoice_due      ON Invoice(dueDate);
CREATE INDEX idx_invoice_number   ON Invoice(invoiceNumber);
CREATE INDEX idx_invoice_order    ON Invoice(orderID);
CREATE INDEX idx_invoice_status   ON Invoice(status);
CREATE INDEX idx_order_customer    ON "Order"(customerID);
CREATE INDEX idx_order_date        ON "Order"(orderDate);
CREATE INDEX idx_orderitem_product ON OrderItem(productID);
CREATE INDEX idx_payment_order     ON Payment(orderID);
CREATE INDEX idx_payment_status    ON Payment(paymentStatus);
CREATE INDEX idx_product_category  ON Product(categoryID);
CREATE INDEX idx_refund_order      ON Refund(orderID);
CREATE INDEX idx_review_customer   ON Review(customerID);
CREATE INDEX idx_review_product    ON Review(productID);
CREATE INDEX idx_supplierorder_product  ON SupplierOrder(productID);
CREATE INDEX idx_supplierorder_status   ON SupplierOrder(status);
CREATE INDEX idx_supplierorder_supplier ON SupplierOrder(supplierID);
COMMIT;
