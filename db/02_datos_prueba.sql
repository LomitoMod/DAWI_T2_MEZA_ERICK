-- T2 MEZA ERICK - datos de prueba
-- Ejecutar: sqlcmd -S .\SQLEXPRESS -E -d dawi_t2 -i 02_datos_prueba.sql

USE dawi_t2;
GO

IF NOT EXISTS (SELECT 1 FROM dbo.libros)
BEGIN
    INSERT INTO dbo.libros (titulo, autor, isbn, stock) VALUES
        (N'¿Quién se ha llevado mi queso?', N'Spencer Johnson', N'9788495787095', 10),
        (N'Platero y yo', N'Juan Ramón Jiménez', N'9788426138149', 5),
        (N'Fuente Ovejuna', N'Lope de Vega', N'9788437602738', 0);
END
GO
