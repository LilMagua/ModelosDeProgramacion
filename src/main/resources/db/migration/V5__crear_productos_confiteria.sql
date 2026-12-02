
-- Eliminar datos del cliente que ahora pertenecen a usuarios.
ALTER TABLE compras
DROP COLUMN tipo_cliente,
DROP COLUMN edad_cliente;

-- Crear el catálogo de productos de confitería.
CREATE TABLE productos_confiteria (
    id BIGSERIAL PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    precio NUMERIC(12,2) NOT NULL,

    CONSTRAINT chk_productos_confiteria_precio
        CHECK (precio > 0)
);
