-- Ajustar las salas existentes para que ninguna supere 20 sillas.
UPDATE salas
SET capacidad = 20
WHERE capacidad > 20;

-- Impedir que se creen o actualicen salas con más de 20 sillas.
ALTER TABLE salas
ADD CONSTRAINT chk_salas_capacidad_maxima
CHECK (capacidad <= 20);
