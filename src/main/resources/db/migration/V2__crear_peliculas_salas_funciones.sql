
-- =============================================
-- TABLA: peliculas
-- =============================================

CREATE TABLE peliculas (
    id BIGSERIAL PRIMARY KEY,
    titulo VARCHAR(150) NOT NULL,
    sinopsis TEXT NOT NULL,
    duracion_minutos INTEGER NOT NULL CHECK (duracion_minutos > 0),
    clasificacion VARCHAR(20) NOT NULL,
    genero VARCHAR(60) NOT NULL,
    idioma VARCHAR(40) NOT NULL,
    formato VARCHAR(20) NOT NULL,
    activa BOOLEAN NOT NULL DEFAULT TRUE
);

-- =============================================
-- TABLA: tipos_sala
-- =============================================

CREATE TABLE tipos_sala (
    id BIGSERIAL PRIMARY KEY,
    nombre VARCHAR(50) NOT NULL UNIQUE,
    descripcion TEXT NOT NULL,
    recargo_porcentaje NUMERIC(5,2) NOT NULL DEFAULT 0
        CHECK (recargo_porcentaje >= 0)
);

-- =============================================
-- TABLA: salas
-- =============================================

CREATE TABLE salas (
    id BIGSERIAL PRIMARY KEY,
    nombre VARCHAR(50) NOT NULL UNIQUE,
    capacidad INTEGER NOT NULL CHECK (capacidad > 0),
    filas INTEGER NOT NULL CHECK (filas > 0),
    columnas INTEGER NOT NULL CHECK (columnas > 0),
    tipo_sala_id BIGINT NOT NULL,
    activa BOOLEAN NOT NULL DEFAULT TRUE,

    CONSTRAINT fk_salas_tipos_sala
        FOREIGN KEY (tipo_sala_id)
        REFERENCES tipos_sala(id),

    CONSTRAINT chk_capacidad_asientos
        CHECK (capacidad <= filas * columnas)
);

-- =============================================
-- TABLA: funciones
-- =============================================

CREATE TABLE funciones (
    id BIGSERIAL PRIMARY KEY,
    pelicula_id BIGINT NOT NULL,
    sala_id BIGINT NOT NULL,
    fecha_hora TIMESTAMP NOT NULL,
    precio_base NUMERIC(12,2) NOT NULL CHECK (precio_base > 0),
    estado VARCHAR(20) NOT NULL,

    CONSTRAINT fk_funciones_peliculas
        FOREIGN KEY (pelicula_id)
        REFERENCES peliculas(id),

    CONSTRAINT fk_funciones_salas
        FOREIGN KEY (sala_id)
        REFERENCES salas(id),

    CONSTRAINT uq_funcion_sala_fecha
        UNIQUE (sala_id, fecha_hora),

    CONSTRAINT chk_funciones_estado
        CHECK (estado IN ('PROGRAMADA', 'CANCELADA', 'FINALIZADA'))
);

-- =============================================
-- INDICES PARA LAS CONSULTAS
-- =============================================

CREATE INDEX idx_funciones_pelicula
    ON funciones(pelicula_id);

CREATE INDEX idx_funciones_fecha
    ON funciones(fecha_hora);

CREATE INDEX idx_funciones_sala
    ON funciones(sala_id);
