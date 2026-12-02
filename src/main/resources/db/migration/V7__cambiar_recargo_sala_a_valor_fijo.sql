-- Cambiar el nombre de la columna.
ALTER TABLE tipos_sala
RENAME COLUMN recargo_porcentaje TO recargo_fijo;

-- Ampliar la precisión para almacenar valores monetarios.
ALTER TABLE tipos_sala
ALTER COLUMN recargo_fijo TYPE NUMERIC(12,2);

-- Asignar los recargos fijos definidos para cada tipo de sala.
UPDATE tipos_sala
SET recargo_fijo = CASE nombre
    WHEN '2D' THEN 0.00
    WHEN '3D' THEN 10000.00
    WHEN 'VIP' THEN 20000.00
    ELSE recargo_fijo
END;
