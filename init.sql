-- Crea la base de datos si no existe
IF NOT EXISTS (SELECT name FROM sys.databases WHERE name = N'vinum_db')
BEGIN
    CREATE DATABASE [vinum_db];
END
GO

USE [vinum_db];
GO

-- Crea el esquema 'master' si no existe
IF NOT EXISTS (SELECT * FROM sys.schemas WHERE name = 'master')
BEGIN
    EXEC('CREATE SCHEMA master');
END
GO

-- Crea la tabla product en el esquema master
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

-- Opcional: Inserta datos de prueba
INSERT INTO master.product (name, category, stock, unit_price, volume_ml, alcohol_percentage)
VALUES 
    ('Vino Tinto Reserva', 'Vinos', 50, 25.99, 750, 13.50),
    ('Cerveza Artesanal', 'Cervezas', 100, 4.50, 330, 5.00);
GO