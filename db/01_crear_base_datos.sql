-- T2 MEZA ERICK - crear base de datos (SQL Server .\SQLEXPRESS)
-- Ejecutar con SSMS o: sqlcmd -S .\SQLEXPRESS -E -i 01_crear_base_datos.sql

USE master;
GO

IF DB_ID('dawi_t2') IS NULL
BEGIN
    CREATE DATABASE dawi_t2;
END
GO

IF NOT EXISTS (SELECT 1 FROM sys.server_principals WHERE name = 'dawi')
BEGIN
    CREATE LOGIN dawi
        WITH PASSWORD = 'Dawi2026!',
             CHECK_POLICY = OFF,
             DEFAULT_DATABASE = dawi_t2;
END
GO

USE dawi_t2;
GO

IF NOT EXISTS (SELECT 1 FROM sys.database_principals WHERE name = 'dawi')
BEGIN
    CREATE USER dawi FOR LOGIN dawi;
    ALTER ROLE db_owner ADD MEMBER dawi;
END
GO

IF OBJECT_ID('dbo.libros', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.libros
    (
        id     BIGINT       IDENTITY(1, 1) NOT NULL,
        titulo NVARCHAR(150) NOT NULL,
        autor  NVARCHAR(100) NOT NULL,
        isbn   NVARCHAR(13)  NOT NULL,
        stock  INT           NOT NULL,
        CONSTRAINT PK_libros PRIMARY KEY (id),
        CONSTRAINT UQ_libros_isbn UNIQUE (isbn)
    );
END
GO
