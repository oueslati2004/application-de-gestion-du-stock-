-- Create products table
CREATE TABLE products (
    id NUMBER PRIMARY KEY,
    name VARCHAR2(100) NOT NULL,
    reference VARCHAR2(50) NOT NULL,
    category VARCHAR2(50) NOT NULL,
    type VARCHAR2(10) NOT NULL CHECK (type IN ('consumable', 'durable')),
    min_stock NUMBER DEFAULT 0,
    current_stock NUMBER DEFAULT 0,
    description CLOB,
    is_critical NUMBER(1) DEFAULT 0 CHECK (is_critical IN (0, 1)), -- BOOLEAN as 0/1
    expiry_date DATE,
    created_at TIMESTAMP DEFAULT SYSTIMESTAMP,
    updated_at TIMESTAMP DEFAULT SYSTIMESTAMP
);

-- Trigger for products.updated_at
CREATE OR REPLACE TRIGGER products_update_timestamp
    BEFORE UPDATE ON products
    FOR EACH ROW
BEGIN
    :NEW.updated_at := SYSTIMESTAMP;
END;
/

-- Create locations table
CREATE TABLE locations (
    id NUMBER PRIMARY KEY,
    name VARCHAR2(100) NOT NULL,
    type VARCHAR2(50) NOT NULL,
    capacity NUMBER,
    description CLOB,
    created_at TIMESTAMP DEFAULT SYSTIMESTAMP,
    updated_at TIMESTAMP DEFAULT SYSTIMESTAMP
);

-- Trigger for locations.updated_at
CREATE OR REPLACE TRIGGER locations_update_timestamp
    BEFORE UPDATE ON locations
    FOR EACH ROW
BEGIN
    :NEW.updated_at := SYSTIMESTAMP;
END;
/

-- Create product_location table
CREATE TABLE product_location (
    id NUMBER PRIMARY KEY,
    product_id NUMBER NOT NULL,
    location_id NUMBER NOT NULL,
    quantity NUMBER NOT NULL,
    CONSTRAINT fk_pl_product FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE,
    CONSTRAINT fk_pl_location FOREIGN KEY (location_id) REFERENCES locations(id) ON DELETE CASCADE
);

-- Create suppliers table
CREATE TABLE suppliers (
    id NUMBER PRIMARY KEY,
    name VARCHAR2(100) NOT NULL,
    address VARCHAR2(255),
    phone VARCHAR2(20),
    email VARCHAR2(100),
    contact_person VARCHAR2(100),
    created_at TIMESTAMP DEFAULT SYSTIMESTAMP,
    updated_at TIMESTAMP DEFAULT SYSTIMESTAMP
);

-- Trigger for suppliers.updated_at
CREATE OR REPLACE TRIGGER suppliers_update_timestamp
    BEFORE UPDATE ON suppliers
    FOR EACH ROW
BEGIN
    :NEW.updated_at := SYSTIMESTAMP;
END;
/

-- Create services table
CREATE TABLE services (
    id NUMBER PRIMARY KEY,
    name VARCHAR2(100) NOT NULL,
    manager VARCHAR2(100),
    phone VARCHAR2(20),
    email VARCHAR2(100),
    description CLOB,
    created_at TIMESTAMP DEFAULT SYSTIMESTAMP,
    updated_at TIMESTAMP DEFAULT SYSTIMESTAMP
);

-- Trigger for services.updated_at
CREATE OR REPLACE TRIGGER services_update_timestamp
    BEFORE UPDATE ON services
    FOR EACH ROW
BEGIN
    :NEW.updated_at := SYSTIMESTAMP;
END;
/

-- Create external_orders table
CREATE TABLE external_orders (
    id NUMBER PRIMARY KEY,
    order_number VARCHAR2(50) NOT NULL,
    supplier_id NUMBER NOT NULL,
    order_date DATE NOT NULL,
    delivery_date DATE,
    status VARCHAR2(10) DEFAULT 'PENDING',
    total_amount NUMBER(10, 2),
    notes CLOB,
    created_by VARCHAR2(100),
    created_at TIMESTAMP DEFAULT SYSTIMESTAMP,
    updated_at TIMESTAMP DEFAULT SYSTIMESTAMP,
    CONSTRAINT fk_eo_supplier FOREIGN KEY (supplier_id) REFERENCES suppliers(id)
);

-- Trigger for external_orders.updated_at
CREATE OR REPLACE TRIGGER external_orders_update_timestamp
    BEFORE UPDATE ON external_orders
    FOR EACH ROW
BEGIN
    :NEW.updated_at := SYSTIMESTAMP;
END;
/

-- Create external_order_items table
CREATE TABLE external_order_items (
    id NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    order_id NUMBER NOT NULL,
    product_id NUMBER NOT NULL,
    quantity NUMBER NOT NULL,
    unit_price NUMBER(10, 2),
    CONSTRAINT fk_eoi_order FOREIGN KEY (order_id) REFERENCES external_orders(id) ON DELETE CASCADE,
    CONSTRAINT fk_eoi_product FOREIGN KEY (product_id) REFERENCES products(id)
);

-- Create internal_orders table
CREATE TABLE internal_orders (
    id NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    order_number VARCHAR2(50) NOT NULL,
    service_id NUMBER NOT NULL,
    order_date DATE NOT NULL,
    status VARCHAR2(10) DEFAULT 'PENDING' CHECK (status IN ('PENDING', 'COMPLETED', 'CANCELLED')),
    notes CLOB,
    created_by VARCHAR2(100),
    created_at TIMESTAMP DEFAULT SYSTIMESTAMP,
    updated_at TIMESTAMP DEFAULT SYSTIMESTAMP,
    CONSTRAINT fk_io_service FOREIGN KEY (service_id) REFERENCES services(id)
);

-- Trigger for internal_orders.updated_at
CREATE OR REPLACE TRIGGER internal_orders_update_timestamp
    BEFORE UPDATE ON internal_orders
    FOR EACH ROW
BEGIN
    :NEW.updated_at := SYSTIMESTAMP;
END;
/

-- Create internal_order_items table
CREATE TABLE internal_order_items (
    id NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    order_id NUMBER NOT NULL,
    product_id NUMBER NOT NULL,
    location_id NUMBER NOT NULL,
    quantity NUMBER NOT NULL,
    CONSTRAINT fk_ioi_order FOREIGN KEY (order_id) REFERENCES internal_orders(id) ON DELETE CASCADE,
    CONSTRAINT fk_ioi_product FOREIGN KEY (product_id) REFERENCES products(id),
    CONSTRAINT fk_ioi_location FOREIGN KEY (location_id) REFERENCES locations(id)
);

-- Create inventory_records table
CREATE TABLE inventory_records (
    id NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    inventory_date DATE NOT NULL,
    status VARCHAR2(11) DEFAULT 'IN_PROGRESS' CHECK (status IN ('IN_PROGRESS', 'COMPLETED')),
    notes CLOB,
    created_by VARCHAR2(100),
    created_at TIMESTAMP DEFAULT SYSTIMESTAMP,
    updated_at TIMESTAMP DEFAULT SYSTIMESTAMP
);

-- Trigger for inventory_records.updated_at
CREATE OR REPLACE TRIGGER inventory_records_update_timestamp
    BEFORE UPDATE ON inventory_records
    FOR EACH ROW
BEGIN
    :NEW.updated_at := SYSTIMESTAMP;
END;
/

-- Create inventory_items table
CREATE TABLE inventory_items (
    id NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    inventory_id NUMBER NOT NULL,
    product_id NUMBER NOT NULL,
    location_id NUMBER NOT NULL,
    expected_quantity NUMBER NOT NULL,
    actual_quantity NUMBER NOT NULL,
    notes CLOB,
    CONSTRAINT fk_ii_inventory FOREIGN KEY (inventory_id) REFERENCES inventory_records(id) ON DELETE CASCADE,
    CONSTRAINT fk_ii_product FOREIGN KEY (product_id) REFERENCES products(id),
    CONSTRAINT fk_ii_location FOREIGN KEY (location_id) REFERENCES locations(id)
);

-- Create users table
CREATE TABLE users (
    id NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    username VARCHAR2(50) NOT NULL UNIQUE,
    password VARCHAR2(255) NOT NULL,
    full_name VARCHAR2(100) NOT NULL,
    email VARCHAR2(100),
    role VARCHAR2(11) NOT NULL CHECK (role IN ('ADMIN', 'STOREKEEPER', 'USER')),
    created_at TIMESTAMP DEFAULT SYSTIMESTAMP,
    updated_at TIMESTAMP DEFAULT SYSTIMESTAMP
);

-- Trigger for users.updated_at
CREATE OR REPLACE TRIGGER users_update_timestamp
    BEFORE UPDATE ON users
    FOR EACH ROW
BEGIN
    :NEW.updated_at := SYSTIMESTAMP;
END;
/

-- Create stock_transactions table
CREATE TABLE stock_transactions (
    id NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    product_id NUMBER NOT NULL,
    location_id NUMBER NOT NULL,
    transaction_type VARCHAR2(10) NOT NULL CHECK (transaction_type IN ('IN', 'OUT', 'TRANSFER', 'ADJUSTMENT')),
    quantity NUMBER NOT NULL,
    reference_type VARCHAR2(13) NOT NULL CHECK (reference_type IN ('EXTERNAL_ORDER', 'INTERNAL_ORDER', 'INVENTORY', 'MANUAL')),
    reference_id NUMBER,
    notes CLOB,
    created_by VARCHAR2(100),
    created_at TIMESTAMP DEFAULT SYSTIMESTAMP,
    CONSTRAINT fk_st_product FOREIGN KEY (product_id) REFERENCES products(id),
    CONSTRAINT fk_st_location FOREIGN KEY (location_id) REFERENCES locations(id)
);