-- ================================================================================ --
-- vinum_aw_full_script.sql --

-- TEAM 02 VINUM AW DATABASE (SQL Server):
-- 1) Creacion de la Base de Datos
-- 2) Creacion Esquemas y Tipos Personalizados
-- 3) Tablas Maestras, Auxiliares y Transaccionales con Restricciones (DEFAULT, UNIQUE, CHECK, etc.)
-- 4) CRUD para las tablas maestras y transaccionales
-- ================================================================================ --

-- Cambiar a master para poder eliminar la base de datos sin bloquearse
USE master;
GO

-- 1) Desconectar usuarios activos y eliminar base de datos previa
IF DB_ID('vinum_aw') IS NOT NULL
BEGIN
    -- Forzar modo SINGLE_USER para desconectar usuarios y cerrar conexiones
    ALTER DATABASE vinum_aw SET SINGLE_USER WITH ROLLBACK IMMEDIATE;
    DROP DATABASE vinum_aw;
END
GO

-- 2) Crear nuevamente la base de datos
CREATE DATABASE vinum_aw;
GO

-- 3) Cambiar el contexto a la nueva base de datos
USE vinum_aw;
GO

-- ===================== --
--  Schemas (Esquemas)
-- ==================== --
IF NOT EXISTS (SELECT 1 FROM sys.schemas WHERE name = 'master') 
    EXEC('CREATE SCHEMA master');
IF NOT EXISTS (SELECT 1 FROM sys.schemas WHERE name = 'transactional') 
    EXEC('CREATE SCHEMA transactional');
IF NOT EXISTS (SELECT 1 FROM sys.schemas WHERE name = 'auxiliary') 
    EXEC('CREATE SCHEMA auxiliary');
GO

-- =================================================== --
--  Custom Data Types (Tipos de datos Personalizados)
-- =================================================== --
IF NOT EXISTS (SELECT 1 FROM sys.types WHERE name = 'doc_type_t' AND is_user_defined = 1)
    CREATE TYPE doc_type_t FROM CHAR(3) NULL;
GO
IF NOT EXISTS (SELECT 1 FROM sys.types WHERE name = 'phone_t' AND is_user_defined = 1)
    CREATE TYPE phone_t FROM CHAR(9) NULL;
GO

-- ================================= --
--  MASTER TABLES (TABLAS MAESTRAS)
-- ================================= --

CREATE TABLE master.client (
    id INT IDENTITY(1,1) PRIMARY KEY,
    name VARCHAR(60) NOT NULL,
    surnames VARCHAR(80) NOT NULL,
    phone_num phone_t NOT NULL,
    doc_type doc_type_t NOT NULL,
    doc_num VARCHAR(15) NOT NULL,
    status BIT NOT NULL DEFAULT 1,
    added_at DATETIME NOT NULL DEFAULT GETDATE(),
    CONSTRAINT UQ_master_client_phone UNIQUE (phone_num),
    CONSTRAINT UQ_master_client_doc UNIQUE (doc_num)
);
GO

CREATE TABLE master.employee (
    id INT IDENTITY(1,1) PRIMARY KEY,
    name VARCHAR(60) NOT NULL,
    surnames VARCHAR(80) NOT NULL,
    phone_num phone_t NOT NULL,
    doc_type doc_type_t NOT NULL,
    doc_num VARCHAR(15) NOT NULL,
    position VARCHAR(50) NOT NULL,
    salary DECIMAL(10,2) NOT NULL CHECK (salary >= 0),
    status BIT NOT NULL DEFAULT 1,
    employed_at DATETIME NOT NULL DEFAULT GETDATE(),
    CONSTRAINT UQ_master_employee_phone UNIQUE (phone_num),
    CONSTRAINT UQ_master_employee_doc UNIQUE (doc_type, doc_num)
);
GO

CREATE TABLE master.product (
    id INT IDENTITY(1,1) PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    category VARCHAR(30) NOT NULL,
    stock INT NOT NULL DEFAULT 0 CHECK (stock >= 0),
    unit_price DECIMAL(10,2) NOT NULL CHECK (unit_price >= 0),
    status BIT NOT NULL DEFAULT 1,
    created_at DATETIME NOT NULL DEFAULT GETDATE(),
    updated_at DATETIME NOT NULL DEFAULT GETDATE(),
    volume_ml INT NULL CHECK (volume_ml >= 0),
    alcohol_percentage DECIMAL(5,2) NULL CHECK (alcohol_percentage >= 0),
    CONSTRAINT UQ_master_product_name UNIQUE (name)
);
GO

-- ======================================== --
-- AUXILIARY TABLE (TABLA AUXILIAR PREVIA)
-- ======================================== --
CREATE TABLE auxiliary.location (
    id INT IDENTITY(1,1) PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    address VARCHAR(200) NOT NULL,
    location GEOGRAPHY NULL,
    CONSTRAINT UQ_aux_location_name UNIQUE (name)
);
GO

CREATE TABLE master.suppliers (
    id INT IDENTITY(1,1) PRIMARY KEY,
    business_name VARCHAR(100) NOT NULL,
    phone phone_t NOT NULL,
    email VARCHAR(120) NOT NULL,
    status BIT NOT NULL DEFAULT 1,
    location_id INT NOT NULL,
    CONSTRAINT UQ_master_suppliers_phone UNIQUE (phone),
    CONSTRAINT UQ_master_suppliers_email UNIQUE (email),
    CONSTRAINT FK_master_suppliers_location FOREIGN KEY (location_id) REFERENCES auxiliary.location (id)
);
GO

CREATE TABLE master.supply (
    id INT IDENTITY(1,1) PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    category VARCHAR(50) NOT NULL,
    unit VARCHAR(20) NOT NULL,
    unit_price DECIMAL(10,2) NOT NULL CHECK (unit_price >= 0),
    stock INT NOT NULL DEFAULT 0 CHECK (stock >= 0),
    status BIT NOT NULL DEFAULT 1,
    created_at DATETIME NOT NULL DEFAULT GETDATE()
);
GO

-- ======================================== --
-- AUXILIARY TABLE (TABLA AUXILIAR PREVIA)
-- ======================================== --
CREATE TABLE auxiliary.payment_method (
    id INT IDENTITY(1,1) PRIMARY KEY,
    name VARCHAR(55) NOT NULL,
    description VARCHAR(200) NULL,
    status BIT NOT NULL DEFAULT 1,
    added_at DATETIME NOT NULL DEFAULT GETDATE(),
    updated_at DATETIME NOT NULL DEFAULT GETDATE(),
    extra_charges DECIMAL(10,2) NOT NULL DEFAULT 0.00
);
GO

-- ============================================= --
--  TRANSACTIONAL TABLES (TABLAS TRANSACCIONALES)
-- ============================================= --

CREATE TABLE transactional.sale (
    id INT IDENTITY(1,1) PRIMARY KEY,
    payment_method_id INT NOT NULL,
    employee_id INT NOT NULL,
    client_id INT NOT NULL,
    sale_date DATETIME NOT NULL DEFAULT GETDATE(),
    status BIT NOT NULL DEFAULT 1,
    CONSTRAINT FK_transactional_sale_payment FOREIGN KEY (payment_method_id) REFERENCES auxiliary.payment_method(id),
    CONSTRAINT FK_transactional_sale_employee FOREIGN KEY (employee_id) REFERENCES master.employee(id),
    CONSTRAINT FK_transactional_sale_client FOREIGN KEY (client_id) REFERENCES master.client(id)
);
GO

CREATE TABLE transactional.purchase (
    id INT IDENTITY(1,1) PRIMARY KEY,
    date DATETIME NOT NULL DEFAULT GETDATE(),
    total DECIMAL(12,2) NOT NULL CHECK (total >= 0),
    suppliers_id INT NOT NULL,
    status BIT NOT NULL DEFAULT 1,
    CONSTRAINT FK_transactional_purchase_supplier FOREIGN KEY (suppliers_id) REFERENCES master.suppliers(id)
);
GO

-- ====================================== --
--  AUXILIARY TABLES (DETALLES)
-- ====================================== --

CREATE TABLE auxiliary.sale_details (
    sale_id INT NOT NULL,
    product_id INT NOT NULL,
    amount INT NOT NULL CHECK (amount > 0),
    unit_price DECIMAL(10,2) NOT NULL CHECK (unit_price >= 0),
    subtotal DECIMAL(12,2) NOT NULL CHECK (subtotal >= 0),
    CONSTRAINT PK_aux_sale_details PRIMARY KEY (sale_id, product_id),
    CONSTRAINT FK_aux_sale_details_product FOREIGN KEY (product_id) REFERENCES master.product(id),
    CONSTRAINT FK_aux_sale_details_sale FOREIGN KEY (sale_id) REFERENCES transactional.sale(id)
);
GO

CREATE TABLE auxiliary.purchase_details (
    purchase_id INT NOT NULL,
    supply_id INT NOT NULL,
    quantity INT NOT NULL CHECK (quantity > 0),
    unit_price DECIMAL(10,2) NOT NULL CHECK (unit_price >= 0),
    CONSTRAINT PK_aux_purchase_details PRIMARY KEY (purchase_id, supply_id),
    CONSTRAINT FK_aux_purchase_details_purchase FOREIGN KEY (purchase_id) REFERENCES transactional.purchase(id),
    CONSTRAINT FK_aux_purchase_details_supply FOREIGN KEY (supply_id) REFERENCES master.supply(id)
);
GO

-- ==================== --
-- CHECKs Adicionales
-- ==================== --
ALTER TABLE master.client ADD CONSTRAINT CHK_master_client_phone_format CHECK (LEN(phone_num) = 9 AND phone_num NOT LIKE '%[^0-9]%');
ALTER TABLE master.employee ADD CONSTRAINT CHK_master_employee_phone_format CHECK (LEN(phone_num) = 9 AND phone_num NOT LIKE '%[^0-9]%');
ALTER TABLE master.suppliers ADD CONSTRAINT CHK_master_suppliers_phone_format CHECK (LEN(phone) = 9 AND phone NOT LIKE '%[^0-9]%');

ALTER TABLE master.client ADD CONSTRAINT CHK_master_client_doctype CHECK (doc_type IN ('DNI','CE','RUC'));
ALTER TABLE master.employee ADD CONSTRAINT CHK_master_employee_doctype CHECK (doc_type IN ('DNI','CE','RUC'));
GO

-- ====================================== --
-- CREATE | INSERTS (CREAR | INSERTAR)
-- ====================================== --

-- Ubicación
INSERT INTO auxiliary.location (name, address, location) VALUES
('Almacén Central', 'Av. Industrial 123, Lima', geography::STPointFromText('POINT(-77.0282 -12.0804)', 4326)),
('Sucursal Norte', 'Av. Los Olivos 456, Lima', geography::STPointFromText('POINT(-77.0421 -11.9962)', 4326)),
('Sucursal Sur', 'Av. Primavera 789, Lima', geography::STPointFromText('POINT(-77.0319 -12.0958)', 4326)),
('Sucursal Este', 'Av. La Molina 101, Lima', geography::STPointFromText('POINT(-76.9595 -12.0802)', 4326)),
('Sucursal Oeste', 'Av. Colonial 202, Lima', geography::STPointFromText('POINT(-77.0550 -12.0468)', 4326)),
('Sucursal Centro', 'Jr. de la Unión 303, Lima', geography::STPointFromText('POINT(-77.0300 -12.0464)', 4326)),
('Sucursal Callao', 'Av. Faucett 404, Callao', geography::STPointFromText('POINT(-77.1140 -12.0290)', 4326)),
('Sucursal Miraflores', 'Av. Larco 999, Lima', geography::STPointFromText('POINT(-77.0282 -12.1214)', 4326)),
('Sucursal San Isidro', 'Av. Arequipa 2450, Lima', geography::STPointFromText('POINT(-77.0365 -12.0931)', 4326)),
('Sucursal San Miguel', 'Av. La Marina 1575, Lima', geography::STPointFromText('POINT(-77.0800 -12.0789)', 4326)),
('Sucursal Ate', 'Av. Metropolitana 505, Lima', geography::STPointFromText('POINT(-76.9435 -12.0472)', 4326)),
('Sucursal Comas', 'Av. Túpac Amaru 3030, Lima', geography::STPointFromText('POINT(-77.0566 -11.9460)', 4326));
GO

-- Cliente (maestra)
INSERT INTO master.client (name, surnames, phone_num, doc_type, doc_num, added_at) VALUES
('Eduardo', 'Soto Quispe', '987654311', 'DNI', '42345678', GETDATE()),
('Carlos', 'Ramirez Soto', '987654321', 'DNI', '12345678', GETDATE()),
('María', 'Fernández López', '912345678', 'DNI', '87654321', GETDATE()),
('José', 'Martínez Vega', '998877665', 'CE', 'X1234567', GETDATE()),
('Lucía', 'Pérez Díaz', '987111222', 'DNI', '44556677', GETDATE()),
('Andrés', 'Gonzales Torres', '976543210', 'CE', 'Y7654321', GETDATE()),
('Ana', 'Fernandez Cruz', '967890123', 'DNI', '56789012', GETDATE()),
('Javier', 'Campos Ruiz', '944123987', 'DNI', '33445566', GETDATE()),
('Natalia', 'Soto Valdez', '933456789', 'DNI', '11223344', GETDATE()),
('Pedro', 'López Ramos', '922567890', 'CE', 'Z9876543', GETDATE()),
('Cecilia', 'Huerta Díaz', '911678901', 'DNI', '22334455', GETDATE());
GO

-- Empleado (maestra)
INSERT INTO master.employee (name, surnames, phone_num, doc_type, doc_num, position, salary, employed_at) VALUES
('Luis', 'Mendoza Ramos', '978654321', 'DNI', '11112222', 'Vendedor', 1500.00, GETDATE()),
('Elena', 'Salas Torres', '988765432', 'DNI', '22223333', 'Cajera', 1300.00, GETDATE()),
('Raul', 'Castillo Paredes', '998876543', 'DNI', '33334444', 'Supervisor', 2000.00, GETDATE()),
('Patricia', 'Campos Silva', '977665544', 'DNI', '44445555', 'Vendedor', 1600.00, GETDATE()),
('Diego', 'Navarro Huaman', '966554433', 'CE', '55556666', 'Repartidor', 1200.00, GETDATE()),
('Carmen', 'Aguilar Rojas', '955443322', 'DNI', '66667777', 'Administradora', 2500.00, GETDATE()),
('Esteban', 'Torres Peña', '933111444', 'DNI', '77778888', 'Vendedor', 1550.00, GETDATE()),
('Beatriz', 'Mendoza Ortiz', '944222555', 'DNI', '88889999', 'Cajera', 1350.00, GETDATE()),
('Sergio', 'Quispe Ramos', '955333666', 'DNI', '99990000', 'Repartidor', 1250.00, GETDATE()),
('Claudia', 'Espinoza Torres', '966444777', 'CE', 'C1234567', 'Supervisora', 2100.00, GETDATE()),
('Rodrigo', 'Vera Salazar', '977555888', 'DNI', 'A1112233', 'Vendedor', 1650.00, GETDATE()),
('Daniela', 'Paredes Ruiz', '988666999', 'DNI', 'B2223344', 'Administradora', 2550.00, GETDATE()),
('María', 'Lozano Ibáñez', '944778899', 'DNI', '66778899', 'Cajera', 1400.00, GETDATE()),
('Andrés', 'Pérez Huayta', '955889900', 'DNI', '77889900', 'Vendedor', 1580.00, GETDATE()),
('Lucía', 'Chávez Campos', '966990011', 'DNI', '88990011', 'Administradora', 2600.00, GETDATE()),
('Carlos', 'Salinas Poma', '977001122', 'CE', 'D3344556', 'Supervisor', 2050.00, GETDATE()),
('Gabriela', 'Montoya Torres', '988112233', 'DNI', '99001122', 'Cajera', 1320.00, GETDATE()),
('Fernando', 'Huamán Rivas', '999223344', 'DNI', '11002233', 'Repartidor', 1250.00, GETDATE()),
('Rosa', 'León Herrera', '933334455', 'DNI', '22003344', 'Vendedora', 1500.00, GETDATE()),
('Julio', 'Campos Dávila', '944445566', 'DNI', '33004455', 'Supervisor', 1980.00, GETDATE()),
('Nathaly', 'Mendoza Ponce', '955556677', 'CE', 'E4455667', 'Cajera', 1380.00, GETDATE()),
('Pedro', 'Soto Aguilar', '966667788', 'DNI', '44005566', 'Repartidor', 1180.00, GETDATE()),
('César', 'Huerta Villanueva', '977778899', 'DNI', '55006677', 'Vendedor', 1600.00, GETDATE()),
('Alejandra', 'Silva Campos', '988889900', 'DNI', '66007788', 'Supervisora', 2100.00, GETDATE()),
('Héctor', 'Valdez Muñoz', '999990011', 'DNI', '77008899', 'Repartidor', 1220.00, GETDATE()),
('Mónica', 'Rosales Quispe', '933001122', 'CE', 'F5566778', 'Administradora', 2480.00, GETDATE()),
('Javier', 'Torres Ramos', '944112233', 'DNI', '88009900', 'Vendedor', 1550.00, GETDATE()),
('Sandra', 'Vega Lozano', '955223344', 'DNI', '99001133', 'Cajera', 1340.00, GETDATE()),
('Miguel', 'Carrillo Ortiz', '966334455', 'DNI', '10002244', 'Supervisor', 2020.00, GETDATE()),
('Katherine', 'Flores Medina', '977445566', 'DNI', '11003355', 'Administradora', 2520.00, GETDATE()),
('Óscar', 'Quinteros Zapata', '988556677', 'DNI', '12004466', 'Repartidor', 1230.00, GETDATE()),
('Lorena', 'Gómez Palacios', '999667788', 'CE', 'G6677889', 'Vendedora', 1590.00, GETDATE());
GO

-- Metodo de Pago (maestra)
INSERT INTO auxiliary.payment_method (name, description, status, added_at, updated_at, extra_charges) VALUES
('Efectivo', 'Pago en efectivo', 1, GETDATE(), GETDATE(), 0.00),
('Tarjeta Crédito', 'Pago con tarjeta de crédito', 1, GETDATE(), GETDATE(), 1.50),
('Tarjeta Débito', 'Pago con tarjeta de débito', 1, GETDATE(), GETDATE(), 0.75),
('Transferencia', 'Pago por transferencia bancaria', 1, GETDATE(), GETDATE(), 0.50),
('Yape', 'Pago con app Yape', 1, GETDATE(), GETDATE(), 0.25),
('Plin', 'Pago con app Plin', 1, GETDATE(), GETDATE(), 0.25),
('PagoLink BCP', 'Pago con link de BCP', 1, GETDATE(), GETDATE(), 0.30),
('Interbank App', 'Pago desde app Interbank', 1, GETDATE(), GETDATE(), 0.35),
('BBVA App', 'Pago desde app BBVA', 1, GETDATE(), GETDATE(), 0.40),
('Scotiabank QR', 'Pago QR Scotiabank', 1, GETDATE(), GETDATE(), 0.45),
('PagoEfectivo', 'Pago con código CIP', 1, GETDATE(), GETDATE(), 0.50);
GO

-- Productos (maestra)
INSERT INTO master.product (name, category, stock, unit_price, created_at, updated_at, volume_ml, alcohol_percentage) VALUES
('Vino Cabernet Sauvignon Reserva', 'Vino', 40, 42.00, GETDATE(), GETDATE(), 750, 13.80),
('Vino Merlot Joven', 'Vino', 30, 33.00, GETDATE(), GETDATE(), 750, 13.20),
('Pisco Torontel', 'Pisco', 20, 55.00, GETDATE(), GETDATE(), 500, 41.50),
('Espumante Extra Brut', 'Espumante', 25, 58.00, GETDATE(), GETDATE(), 750, 11.00),
('Vino Blanco Chardonnay', 'Vino', 35, 37.00, GETDATE(), GETDATE(), 750, 12.80),
('Pisco Mosto Verde Italia', 'Pisco', 18, 70.00, GETDATE(), GETDATE(), 500, 43.50),
('Vino Syrah Reserva', 'Vino', 22, 45.00, GETDATE(), GETDATE(), 750, 13.50),
('Espumante Rosé', 'Espumante', 20, 50.00, GETDATE(), GETDATE(), 750, 10.80),
('Vino Tinto Gran Reserva', 'Vino', 28, 48.00, GETDATE(), GETDATE(), 750, 14.00),
('Pisco Quebranta Selección', 'Pisco', 26, 53.00, GETDATE(), GETDATE(), 500, 42.00),
('Vino Blanco Sauvignon Blanc', 'Vino', 33, 34.00, GETDATE(), GETDATE(), 750, 12.30),
('Espumante Dulce Natural', 'Espumante', 18, 52.00, GETDATE(), GETDATE(), 750, 9.50),
('Vino Malbec Gran Cosecha', 'Vino', 40, 39.00, GETDATE(), GETDATE(), 750, 13.70);
GO

-- Proveedores (maestra)
INSERT INTO master.suppliers (business_name, phone, email, status, location_id) VALUES
('Corchos Andinos S.A.C.', '999111222', 'ventas@corchosandinos.com', 1, 1),
('Vidriería Peruana S.R.L.', '988222333', 'contacto@vidrieriaperuana.com', 1, 2),
('Etiquetas Creativas E.I.R.L.', '977333444', 'info@etiquetascreativas.pe', 1, 3),
('Empaques del Sur S.A.', '966444555', 'ventas@empaquesdelsur.com', 1, 1),
('Distribuidora Industrial Norte', '955555666', 'comercial@dinorte.com', 1, 2),
('Bodegas Unidas SAC', '944333221', 'contacto@bodegasunidas.com', 1, 3),
('Cajas y Embalajes SAC', '933112233', 'contacto@cajasyembalajes.pe', 1, 4),
('Vidrialux SAC', '922223344', 'ventas@vidrialux.pe', 1, 5),
('Impresiones del Norte', '911334455', 'info@impresionesnorte.pe', 1, 6),
('Distribuciones Lima', '900445566', 'ventas@dislima.pe', 1, 7),
('Bodegas del Valle', '988556677', 'contacto@bodegasvalle.pe', 1, 8),
('Corchos Selectos EIRL', '977667788', 'ventas@corchosselectos.pe', 1, 9);
GO

-- Suministro (maestra)
INSERT INTO master.supply (name, category, unit, unit_price, stock, status, created_at) VALUES
('Corcho Premium', 'Corcho', 'paquete', 0.50, 500, 1, GETDATE()),
('Botella de vidrio 750ml', 'Envase', 'paquete', 2.00, 300, 1, GETDATE()),
('Etiqueta adhesiva vino tinto', 'Etiqueta', 'paquete (100)', 15.00, 50, 1, GETDATE()),
('Caja de cartón 6 botellas', 'Empaque', 'paquete', 3.50, 100, 1, GETDATE()),
('Botella de vidrio 500ml', 'Envase', 'paquete', 1.80, 200, 1, GETDATE()),
('Etiqueta adhesiva Pisco', 'Etiqueta', 'paquete (100)', 12.00, 40, 1, GETDATE()),
('Caja de cartón 12 botellas', 'Empaque', 'paquete', 4.50, 80, 1, GETDATE()),
('Etiqueta adhesiva espumante', 'Etiqueta', 'paquete (100)', 14.00, 45, 1, GETDATE()),
('Corcho Natural', 'Corcho', 'paquete', 0.60, 300, 1, GETDATE()),
('Botella 1L', 'Envase', 'paquete', 2.50, 250, 1, GETDATE()),
('Etiqueta dorada pisco', 'Etiqueta', 'paquete (100)', 16.00, 60, 1, GETDATE()),
('Caja de exportación', 'Empaque', 'paquete', 5.00, 50, 1, GETDATE());
GO

-- Compra (transaccional)
INSERT INTO transactional.purchase (date, total, suppliers_id, status) VALUES
(GETDATE(), 350.00, 1, 1),
(GETDATE(), 170.00, 2, 1),
(GETDATE(), 250.00, 1, 1),
(GETDATE(), 145.00, 2, 1),
(GETDATE(), 350.00, 3, 1),
(GETDATE(), 180.00, 3, 1),
(GETDATE(), 420.00, 7, 1),
(GETDATE(), 260.00, 8, 1),
(GETDATE(), 310.00, 9, 1),
(GETDATE(), 295.00, 10, 1),
(GETDATE(), 210.00, 11, 1),
(GETDATE(), 400.00, 12, 1);
GO

-- Detalles de Compra (auxiliar)
INSERT INTO auxiliary.purchase_details (purchase_id, supply_id, quantity, unit_price) VALUES
(1, 1, 100, 0.50),
(1, 2, 80, 2.00),
(2, 3, 10, 15.00),
(2, 4, 20, 3.50),
(3, 5, 50, 1.80),
(3, 6, 30, 12.00),
(4, 7, 50, 4.50),
(5, 8, 20, 14.00),
(6, 9, 100, 0.60),
(7, 10, 80, 2.50),
(8, 11, 30, 16.00),
(9, 12, 40, 5.00);
GO

-- Ventas (transaccional)
INSERT INTO transactional.sale (payment_method_id, employee_id, client_id, sale_date, status) VALUES
(2, 1, 1, GETDATE(), 1),
(3, 2, 2, GETDATE(), 1),
(1, 3, 3, GETDATE(), 1),
(4, 4, 4, GETDATE(), 1),
(5, 5, 5, GETDATE(), 1),
(6, 6, 6, GETDATE(), 1),
(7, 7, 7, GETDATE(), 1),
(8, 8, 8, GETDATE(), 1),
(9, 9, 9, GETDATE(), 1),
(10, 10, 10, GETDATE(), 1),
(11, 11, 11, GETDATE(), 1),
(11, 12, 11, GETDATE(), 1); -- Cambiado client_id de 12 a 11
GO

-- Detalles de Ventas (auxiliar)
INSERT INTO auxiliary.sale_details (sale_id, product_id, amount, unit_price, subtotal) VALUES
(1, 1, 2, 35.00, 70.00),
(1, 2, 1, 30.00, 30.00),
(2, 3, 2, 45.00, 90.00),
(3, 4, 1, 50.00, 50.00),
(4, 5, 3, 28.00, 84.00),
(5, 6, 1, 55.00, 55.00),
(7, 7, 2, 52.00, 104.00),
(8, 8, 1, 38.00, 38.00),
(9, 9, 3, 32.00, 96.00),
(10, 10, 2, 60.00, 120.00),
(11, 11, 1, 65.00, 65.00),
(11, 12, 2, 40.00, 80.00); -- Cambiado sale_id de 12 a 11
GO

-- =============================== --
--  READ | SELECT (LEER | LISTAR)
-- =============================== --

-- Cliente
SELECT * FROM master.client;
SELECT name, surnames FROM master.client;
SELECT * FROM master.client WHERE status = 1;
SELECT * FROM master.client WHERE doc_type = 'DNI';
SELECT * FROM master.client WHERE id = 2;
SELECT * FROM master.client ORDER BY added_at DESC;
GO

-- Empleado
SELECT * FROM master.employee;
SELECT name, position, salary FROM master.employee;
SELECT * FROM master.employee WHERE status = 1;
SELECT * FROM master.employee WHERE salary > 1500;
SELECT * FROM master.employee WHERE position = 'Vendedor';
SELECT * FROM master.employee ORDER BY employed_at DESC;
GO

-- Producto
SELECT * FROM master.product;
SELECT name, category, stock FROM master.product;
SELECT * FROM master.product WHERE stock > 20;
SELECT * FROM master.product WHERE category = 'Vino';
SELECT * FROM master.product WHERE unit_price BETWEEN 30 AND 50;
SELECT * FROM master.product ORDER BY created_at DESC;
GO

-- Ventas
SELECT * FROM transactional.sale;
SELECT * FROM transactional.sale WHERE status = 1;
SELECT * FROM transactional.sale WHERE payment_method_id = 2;
SELECT * FROM transactional.sale WHERE client_id = 3;
SELECT * FROM transactional.sale WHERE employee_id = 4;
SELECT * FROM transactional.sale ORDER BY sale_date DESC;
GO

-- Detalles de Ventas
SELECT * FROM auxiliary.sale_details;
SELECT * FROM auxiliary.sale_details WHERE amount > 1;
SELECT * FROM auxiliary.sale_details WHERE subtotal > 50;
SELECT * FROM auxiliary.sale_details WHERE product_id = 2;
SELECT * FROM auxiliary.sale_details WHERE sale_id = 3;
SELECT * FROM auxiliary.sale_details ORDER BY subtotal DESC;
GO

-- Proveedores
SELECT * FROM master.suppliers;
SELECT * FROM master.suppliers WHERE status = 1;
SELECT business_name, email FROM master.suppliers;
SELECT * FROM master.suppliers WHERE location_id = 2;
SELECT * FROM master.suppliers WHERE phone LIKE '99%';
SELECT * FROM master.suppliers ORDER BY business_name ASC;
GO

-- Suministro
SELECT * FROM master.supply;
SELECT * FROM master.supply WHERE stock > 100;
SELECT * FROM master.supply WHERE category = 'Envase';
SELECT * FROM master.supply WHERE unit_price > 2.00;
SELECT * FROM master.supply WHERE status = 1;
SELECT * FROM master.supply ORDER BY created_at DESC;
GO

-- Compra
SELECT * FROM transactional.purchase;
SELECT * FROM transactional.purchase WHERE total > 200;
SELECT * FROM transactional.purchase WHERE suppliers_id = 1;
SELECT * FROM transactional.purchase WHERE status = 1;
SELECT * FROM transactional.purchase WHERE date >= DATEADD(DAY,-7,GETDATE());
SELECT * FROM transactional.purchase ORDER BY total DESC;
GO

-- Detalles de Compra
SELECT * FROM auxiliary.purchase_details;
SELECT * FROM auxiliary.purchase_details WHERE quantity > 50;
SELECT * FROM auxiliary.purchase_details WHERE unit_price > 2;
SELECT * FROM auxiliary.purchase_details WHERE purchase_id = 2;
SELECT * FROM auxiliary.purchase_details WHERE supply_id = 3;
SELECT * FROM auxiliary.purchase_details ORDER BY quantity DESC;
GO