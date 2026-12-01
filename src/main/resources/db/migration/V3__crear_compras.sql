
CREATE TABLE compras (
    id BIGSERIAL PRIMARY KEY,
    cliente_id BIGINT NOT NULL,
    funcion_id BIGINT NOT NULL,
    estado VARCHAR(20) NOT NULL,
    tipo_cliente VARCHAR(20) NOT NULL,
    edad_cliente INTEGER NOT NULL,
    fecha_creacion TIMESTAMP NOT NULL,
    total NUMERIC(12,2) NOT NULL DEFAULT 0,

    CONSTRAINT fk_compras_usuarios
        FOREIGN KEY (cliente_id) REFERENCES usuarios(id),

    CONSTRAINT fk_compras_funciones
        FOREIGN KEY (funcion_id) REFERENCES funciones(id),

    CONSTRAINT chk_compras_estado
        CHECK (estado IN ('PENDIENTE', 'CONFIRMADA', 'PAGADA', 'CANCELADA', 'UTILIZADA')),

    CONSTRAINT chk_compras_tipo_cliente
        CHECK (tipo_cliente IN ('GENERAL', 'ESTUDIANTE', 'AFILIADO')),

    CONSTRAINT chk_compras_edad
        CHECK (edad_cliente >= 0),

    CONSTRAINT chk_compras_total
        CHECK (total >= 0)
);

CREATE TABLE entradas (
    id BIGSERIAL PRIMARY KEY,
    compra_id BIGINT NOT NULL,
    codigo_asiento VARCHAR(10) NOT NULL,
    precio NUMERIC(12,2) NOT NULL,

    CONSTRAINT fk_entradas_compras
        FOREIGN KEY (compra_id) REFERENCES compras(id),

    CONSTRAINT chk_entradas_precio
        CHECK (precio > 0),

    CONSTRAINT uq_entradas_compra_asiento
        UNIQUE (compra_id, codigo_asiento)
);

CREATE TABLE detalles_compra (
    id BIGSERIAL PRIMARY KEY,
    compra_id BIGINT NOT NULL,
    descripcion VARCHAR(150) NOT NULL,
    cantidad INTEGER NOT NULL,
    precio_unitario NUMERIC(12,2) NOT NULL,
    subtotal NUMERIC(12,2) NOT NULL,

    CONSTRAINT fk_detalles_compras
        FOREIGN KEY (compra_id) REFERENCES compras(id),

    CONSTRAINT chk_detalles_cantidad
        CHECK (cantidad > 0),

    CONSTRAINT chk_detalles_precio
        CHECK (precio_unitario > 0),

    CONSTRAINT chk_detalles_subtotal
        CHECK (subtotal > 0)
);

CREATE INDEX idx_compras_cliente ON compras(cliente_id);
CREATE INDEX idx_compras_funcion ON compras(funcion_id);
CREATE INDEX idx_entradas_compra ON entradas(compra_id);
CREATE INDEX idx_detalles_compra ON detalles_compra(compra_id);
