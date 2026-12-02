# CineAndes

Servicio web para la venta de boletas de una cadena de cines (ficticia), desarrollado con **Java 21, Spring Boot, PostgreSQL y Thymeleaf**. Es el **Caso B** del proyecto final del curso *Modelos de Programación*: integrar varios patrones de diseño en un mismo sistema que funcione, expuesto como API REST y como interfaz web.

**Estado:** el sistema permite gestionar usuarios y funciones (consultando las sillas disponibles de cada una), crear compras (con sillas y combos de confitería), calcular el precio con el recargo de la sala y la tarifa que corresponda, confirmar, cancelar y pagar la compra con una pasarela externa simulada, y consultar un resumen de ventas. Las limitaciones conocidas están en la [sección 11](#11-alcance-actual-y-limitaciones).

**Contenido**

1. [Descripción del caso y tecnologías](#1-descripción-del-caso-y-tecnologías)
2. [Cómo ejecutar el proyecto](#2-cómo-ejecutar-el-proyecto)
3. [Arquitectura y estructura](#3-arquitectura-y-estructura)
4. [Funcionalidades](#4-funcionalidades)
5. [Patrones de diseño](#5-patrones-de-diseño)
6. [Rutas](#6-rutas)
7. [Diagramas de clases](#7-diagramas-de-clases)
8. [Diagrama de componentes](#8-diagrama-de-componentes)
9. [Diagrama de base de datos](#9-diagrama-de-base-de-datos)
10. [Reglas de negocio y decisiones de diseño](#10-reglas-de-negocio-y-decisiones-de-diseño)
11. [Alcance actual y limitaciones](#11-alcance-actual-y-limitaciones)
12. [Aportes por integrante](#12-aportes-por-integrante)
13. [Reflexión](#13-reflexión)

---

## 1. Descripción del caso y tecnologías

**CineAndes** es una cadena de cines con salas de tres tipos: 2D, 3D y VIP (sillas reclinables). El servicio permite consultar la cartelera de funciones y sus sillas disponibles, comprar sillas con productos de confitería, calcular el precio con el recargo del tipo de sala y la tarifa que corresponda al cliente, confirmar o cancelar la compra, cobrarla mediante una pasarela de pago externa (simulada) y consultar un resumen de ventas.

| Término | Significado en el sistema |
|---|---|
| **Sala** | Lugar de proyección. Tiene capacidad (máximo **20 sillas**), filas, columnas y un tipo (2D, 3D o VIP). |
| **Recargo de sala** | Valor fijo en pesos que se suma al precio base de la función según el tipo de sala: 2D $0, 3D $10.000, VIP $20.000. |
| **Función** | Una película proyectada en una sala, en una fecha y hora, con un precio base y un estado (`PROGRAMADA`, `CANCELADA`, `FINALIZADA`). |
| **Compra** | Las sillas (entradas) de una función para un cliente, más los productos de confitería opcionales. Nace `PENDIENTE`. |
| **Confitería** | Productos del catálogo (palomitas, gaseosas, agua) que se pueden combinar y suman al total. |
| **Tarifa** | Forma de cobrar la entrada, aplicada sobre el precio con recargo: general, estudiante, socio (afiliado) o día del cine (martes). |

| Tecnología | Uso |
|---|---|
| Java 21 | Lenguaje de programación |
| Spring Boot 4.2.0 | Framework principal (Spring MVC, controladores REST y web) |
| Maven (con `mvnw`) | Dependencias y construcción |
| PostgreSQL 16 | Base de datos |
| Spring Data JPA + Hibernate | Persistencia y mapeo objeto-relacional |
| Flyway | Migraciones de la base de datos |
| Thymeleaf, HTML y CSS | Interfaz web |

---

## 2. Cómo ejecutar el proyecto

### 2.1. Requisitos previos

1. Java JDK **21**.
2. Apache Maven 3.8.7 o superior (o usar el wrapper `./mvnw` incluido).
3. PostgreSQL 16 o superior, en ejecución.
4. Git.

```bash
java -version
mvn -version
psql --version
git --version
```

Es importante que Maven use Java 21.

### 2.2. Clonar el repositorio

```bash
git clone https://github.com/LilMagua/ModelosDeProgramacion.git
cd ModelosDeProgramacion
```

### 2.3. Crear la base de datos

**Linux:**

```bash
sudo -u postgres psql
```

**Windows** (PowerShell o CMD; si `psql` no se reconoce, agregar la carpeta `bin` de PostgreSQL al `PATH`):

```bash
psql -U postgres
```

En ambos casos, dentro de `psql`:

```sql
CREATE USER cineandes_app WITH PASSWORD '1234';
CREATE DATABASE cineandes OWNER cineandes_app;
\q
```

Comprobar la conexión:

```bash
psql -h localhost -U cineandes_app -d cineandes
```

### 2.4. Configurar la conexión

Archivo `src/main/resources/application.properties`:

```properties
spring.application.name=cineandes

# Conexion con PostgreSQL
spring.datasource.url=jdbc:postgresql://localhost:5432/cineandes
spring.datasource.username=cineandes_app
spring.datasource.password=1234
spring.datasource.driver-class-name=org.postgresql.Driver

# Configuracion de Hibernate
spring.jpa.hibernate.ddl-auto=validate
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true

# Configuracion de Flyway
spring.flyway.enabled=true
```

Si se usa otra contraseña, hay que cambiar `spring.datasource.password`. Las credenciales de arriba son de ejemplo para desarrollo local: no se deben publicar contraseñas reales en el repositorio.

### 2.5. Ejecutar

Desde la raíz del proyecto:

```bash
mvn clean install
mvn spring-boot:run
```

> `mvn clean install` ejecuta el test de arranque (`CineandesApplicationTests`), que levanta el contexto de Spring y por eso **necesita PostgreSQL accesible**. Si solo se quiere compilar, usar `mvn clean install -DskipTests`.

También se puede ejecutar con `./mvnw spring-boot:run` o iniciando la clase `CineandesApplication` desde el IDE.

### 2.6. Inicialización automática

**No hay que ejecutar manualmente los scripts SQL ni cargar datos.** Al iniciar, la aplicación:

1. Se conecta a PostgreSQL con las credenciales de `application.properties`.
2. Flyway aplica las migraciones pendientes (`V1` a `V7`) y crea o ajusta las tablas.
3. Hibernate valida que las entidades coincidan con las tablas (`ddl-auto=validate`).
4. Unas clases `CommandLineRunner` en `config/` insertan los datos de ejemplo, **solo si la tabla correspondiente está vacía**, por lo que reiniciar no duplica datos.

Datos de ejemplo que se cargan:

| Dato | Contenido |
|---|---|
| **Tipos de sala** (creados con las fábricas) | 2D (recargo $0), 3D (recargo fijo $10.000), VIP (recargo fijo $20.000) |
| **Salas** (capacidad de **20 sillas** cada una, el máximo permitido) | Sala 1: 2D, plano 10×10 · Sala 2: 3D, plano 8×10 · Sala VIP: VIP, plano 5×6 |
| **Películas** | Interestelar (12+), El origen (12+), Coco (TP), Avatar (12+) |
| **Funciones** (precio base, sin recargo de sala) | Interestelar en Sala 1 a las 14:00 ($15.000) y El origen en Sala 2 a las 16:00 ($18.000), ambas dentro de 3 días · Avatar en Sala 1 a las 19:00 ($22.000), dentro de 4 días · Coco en Sala VIP a las 18:00 ($20.000), el **próximo martes**, para poder probar la tarifa del día del cine |
| **Productos de confitería** | Palomitas pequeñas ($8.000), Palomitas grandes ($12.000), Gaseosa pequeña ($5.000), Gaseosa grande ($8.000), Agua ($4.000) |

> **No se crean usuarios de ejemplo.** Para comprar hace falta un usuario con rol `USUARIO`, con edad y tipo de cliente. Se crea desde `/usuarios/crear` o con `POST /api/usuarios` (ver ejemplo abajo).

> **Si la base de datos ya tenía datos de una versión anterior**, la carga de ejemplo no se repite (solo inserta en tablas vacías), pero las migraciones sí se aplican: `V6` baja a 20 la capacidad de las salas que tuvieran más y `V7` convierte el recargo de los tipos de sala en un valor fijo ($10.000 para 3D, $20.000 para VIP). Para partir de datos de ejemplo nuevos hay que recrear la base de datos (sección 2.3).

### 2.7. Acceder y probar

Con la aplicación en marcha: `http://localhost:8080` (interfaz web) y `http://localhost:8080/api/...` (API REST).

Ejemplo del flujo completo con `curl` (las fechas de las funciones dependen del día en que se arranque la aplicación; consultar los ids con `GET /api/funciones`):

```bash
# 1. Crear un cliente (rol USUARIO exige edad y tipoCliente: GENERAL, ESTUDIANTE o AFILIADO)
curl -X POST http://localhost:8080/api/usuarios -H "Content-Type: application/json" \
  -d '{"nombre":"Ana Torres","username":"ana","contrasena":"1234","rol":"USUARIO","edad":22,"tipoCliente":"ESTUDIANTE"}'

# 2. Consultar las funciones (cada una trae su lista de sillasDisponibles)
curl http://localhost:8080/api/funciones

# 3. Crear una compra: 2 sillas y un producto de confitería (el recargo de sala y la tarifa se aplican solos)
curl -X POST http://localhost:8080/api/compras -H "Content-Type: application/json" \
  -d '{"clienteId":1,"funcionId":1,"asientos":["A1","A2"],
       "detalles":[{"descripcion":"Palomitas grandes","cantidad":1,"precioUnitario":12000,"subtotal":12000}]}'

# 4. Confirmar, pagar y ver el resumen
curl -X POST http://localhost:8080/api/compras/1/confirmar
curl -X POST http://localhost:8080/api/compras/1/pagar
curl http://localhost:8080/api/resumen

# Caso de error: repetir la compra con las mismas sillas devuelve 409
#   {"error":"El asiento A1 ya está ocupado."}   (el mensaje indica el asiento ocupado)
```

---

## 3. Arquitectura y estructura

El proyecto está organizado en capas con una regla central: **el dominio es Java puro y no depende de Spring ni de la base de datos.** Se verificó que ninguna clase de `dominio/` importa `org.springframework`, `jakarta` ni `javax.persistence`.

| Paquete | Responsabilidad |
|---|---|
| `dominio` | Modelo, **patrones de diseño**, reglas de negocio, excepciones y los **puertos** (interfaces `*Repositorio`, `DisponibilidadAsientos`, `PasarelaPago`). Sin Spring. |
| `servicios` | Casos de uso: coordinan el dominio y los repositorios (`@Service`). |
| `persistencia.postgres` | Implementación de los puertos con JPA/Hibernate: `entidades`, `repositorios` (Spring Data) y `adaptadores` (clases `*RepositorioPostgres`). |
| `web` | Controladores MVC (Thymeleaf) y REST, DTO y el manejador de errores. |
| `config` | Ensamblaje de la pasarela de pago y carga de datos de ejemplo. |

La persistencia en PostgreSQL se hizo **sin que el dominio conozca JPA**: el dominio define las interfaces de repositorio y la implementación vive fuera de él. Las clases de `persistencia/.../adaptadores` implementan esos puertos y **no cuentan como el patrón Adapter** de la sección 5 (ese es `AdaptadorPasarelaPago`).

```text
src/
├── main/
│   ├── java/com/cineandes/
│   │   ├── CineandesApplication.java
│   │   ├── config/                  Pasarela de pago y datos de ejemplo
│   │   ├── dominio/                 Java puro, SIN Spring
│   │   │   ├── compras/             Compra, CompraBuilder, EstadoCompra...
│   │   │   │   ├── estrategias/     Strategy: tarifas
│   │   │   │   └── validaciones/    Chain of Responsibility
│   │   │   ├── confiteria/          Decorator
│   │   │   ├── excepciones/
│   │   │   ├── funciones/  peliculas/  usuarios/
│   │   │   ├── pagos/               Adapter (+ externos/ la pasarela simulada)
│   │   │   ├── repositorios/        Puertos
│   │   │   └── salas/fabricas/      Factory Method
│   │   ├── persistencia/postgres/   adaptadores · entidades · repositorios
│   │   ├── servicios/
│   │   └── web/                     controladores · dto · errores
│   └── resources/
│       ├── db/migration/            V1 ... V7 (Flyway)
│       ├── static/  templates/      Interfaz web
│       └── application.properties
└── test/
```

---

## 4. Funcionalidades

| # | Funcionalidad | Ruta | Estado |
|---|---|---|---|
| F1 | Listar las funciones | `GET /api/funciones` | Implementado |
| F1 | Consultar las sillas disponibles de una función | `GET /api/funciones` · `GET /api/funciones/{id}` (campo `sillasDisponibles`) | Implementado |
| F2 | Crear una compra calculando el precio con el recargo de sala y la tarifa que aplique | `POST /api/compras` | Implementado |
| F3 | Consultar una compra | `GET /api/compras/{id}` | Implementado |
| F4 | Confirmar y cancelar una compra | `POST /api/compras/{id}/confirmar` · `.../cancelar` | Implementado |
| F5 | Pagar con la pasarela externa simulada | `POST /api/compras/{id}/pagar` | Implementado |
| F6 | Resumen de compras, entradas e ingresos | `GET /api/resumen` | Implementado (calculado al consultar, ver sección 11) |

Además: CRUD de **usuarios** (web y REST) y CRUD de **funciones** (web y REST), y la interfaz web de compras y resumen.

Las sillas disponibles de una función son las sillas `A1` … `A{capacidad}` de su sala que no están ocupadas por una compra no cancelada (`FuncionServicio.obtenerSillasDisponibles`). Se devuelven en la API REST y se muestran también en el listado web `/funciones`.

---

## 5. Patrones de diseño

Se aplican **6 patrones**, con el reparto exigido: **2 creacionales, 2 estructurales y 2 de comportamiento**. Cada uno resuelve un problema concreto del sistema; los problemas están numerados según el banco de la guía (P1, P2...).

| Problema (banco) | Patrón | Categoría | Clases que lo implementan | Archivos |
|---|---|---|---|---|
| **P1.** Una compra tiene muchos datos (cliente, función, entradas, detalles, estado) y se arma paso a paso | **Builder** | Creacional | `CompraBuilder` → `Compra` | `dominio/compras/CompraBuilder.java`, `Compra.java` |
| **P2.** Cada tipo de sala (2D, 3D, VIP) se crea con nombre, descripción y recargo propios, y se agregarán más tipos | **Factory Method** | Creacional | `TipoSalaFactory` (abstracta), `TipoSala2DFactory`, `TipoSala3DFactory`, `TipoSalaVIPFactory` | `dominio/salas/fabricas/*.java` |
| **P4.** Los productos de confitería se combinan y cada adicional cambia el nombre y el precio | **Decorator** | Estructural | `ProductoConfiteria` (interfaz), `ProductoBase`, `DecoradorProducto` (abstracta), `ProductoAdicional` | `dominio/confiteria/*.java` |
| **P5.** El cobro lo hace una pasarela externa cuyo contrato no coincide con el del sistema | **Adapter** | Estructural | `PasarelaPago` (interfaz objetivo), `AdaptadorPasarelaPago`, `PasarelaExternaSimulada` (adaptada) | `dominio/pagos/*.java`, `dominio/pagos/externos/PasarelaExternaSimulada.java` |
| **P9.** La tarifa se calcula distinto según el caso (general, estudiante, socio, día del cine) y debe poder cambiar | **Strategy** | Comportamiento | `EstrategiaTarifa` (interfaz), `TarifaGeneral`, `TarifaEstudiante`, `TarifaSocio`, `TarifaDiaCine` | `dominio/compras/estrategias/*.java` |
| **P10.** Antes de crear una compra hay varias validaciones (datos, función, cantidad, asientos, edad) que pueden variar | **Chain of Responsibility** | Comportamiento | `ValidadorCompraHandler`, `ValidadorCompraBase`, `ValidadorCompra`, `ValidadorFuncion`, `ValidadorCantidadEntradas`, `ValidadorDisponibilidadAsientos`, `ValidadorEdad`, `CadenaValidacionCompra` | `dominio/compras/validaciones/*.java` |

### 5.1. Qué problema resuelve cada uno y qué pasaría sin él

| Patrón | Dónde se usa | Sin el patrón |
|---|---|---|
| **Builder** | `CompraServicio.crear` arma la `Compra` con `new CompraBuilder().cliente(...).funcion(...).entradas(...).detalles(...).estado(...).construir()`. `construir()` fija la fecha y calcula el total. | Un constructor de 8 parámetros, con `null` para los que aún no existen (`id`, `total`), y el cálculo del total repetido en cada sitio que cree una compra. |
| **Factory Method** | `DatosInicialesConfig` crea los tipos de sala con `new TipoSala2DFactory().crearTipoSala()` y equivalentes. | Los datos de cada tipo (descripción y recargo) quedarían como literales dispersos en la configuración. Para agregar un tipo (por ejemplo, 4DX) bastaría con una fábrica nueva. |
| **Decorator** | `ComprasControlador` (interfaz web) parte de un `ProductoBase` del catálogo y le envuelve un `ProductoAdicional` si se elige un combo; nombre y precio salen de la composición. | Una clase por cada combinación (palomitas + gaseosa, palomitas + agua...) o un `if` por cada caso. |
| **Adapter** | `PagoServicio` solo conoce `PasarelaPago.procesarPago(compraId, monto)`. El adaptador convierte el id en la referencia `COMPRA-{id}`, llama a `ejecutarCobro` y traduce el código `"00"` a `true`. | `PagoServicio` conocería el formato de la pasarela (referencias de texto y códigos `00`/`05`/`51`); cambiar de proveedor obligaría a editar el servicio. |
| **Strategy** | `CompraServicio.seleccionarTarifa` elige la estrategia y `calcularPrecio(precioBase + recargo de sala)` fija el precio de cada entrada. | Un bloque `if/else` con los porcentajes dentro del cálculo de precios. Cada tarifa nueva modificaría esa lógica. |
| **Chain of Responsibility** | `CadenaValidacionCompra` encadena los cinco validadores; cada uno valida lo suyo y llama a `validarSiguiente`. | Un método único con todas las validaciones: difícil de leer, de probar y de reordenar. |

### 5.2. Cómo colaboran: el caso de uso «crear compra» (F2)

```text
POST /api/compras
  └─ CompraServicio.crear(clienteId, funcionId, entradas, detalles)
       1. busca el cliente y la función en los repositorios (puertos)
       2. Strategy ........ seleccionarTarifa() → EstrategiaTarifa.calcularPrecio(precioBase + recargoFijo de la sala)
                            fija el precio de cada Entrada
       3. Builder ......... CompraBuilder arma la Compra en estado PENDIENTE y calcula el total
       4. Chain ........... CadenaValidacionCompra.validar():
                            ValidadorCompra → ValidadorFuncion → ValidadorCantidadEntradas
                            → ValidadorDisponibilidadAsientos → ValidadorEdad
       5. guarda la Compra con CompraRepositorio (puerto) → 201 Created

POST /api/compras/{id}/pagar
  └─ PagoServicio.pagar(id) → Adapter: PasarelaPago → PasarelaExternaSimulada

GET /api/funciones   (y /api/funciones/{id})
  └─ FuncionServicio.obtenerSillasDisponibles(funcion)
       DisponibilidadAsientos (puerto) → asientos ocupados; sillas A1..A{capacidad} menos las ocupadas
```

El **Decorator** interviene en la interfaz web: `ComprasControlador` construye los productos con `ProductoBase`/`ProductoAdicional` y genera los `DetalleCompra`. El **Factory Method** se usa al sembrar los tipos de sala. No se usa Singleton: ningún problema del sistema lo justifica, porque Spring ya entrega una única instancia de los servicios y la configuración de la aplicación vive en `application.properties`.

---

## 6. Rutas

Los errores de la API REST se devuelven como JSON `{"error": "mensaje"}`. `ManejadorErroresRest` convierte las excepciones en códigos HTTP:

| Excepción | Código |
|---|---|
| `IllegalArgumentException` (datos inválidos, reglas incumplidas) o JSON mal formado | **400** |
| `PagoRechazadoException` | **402** |
| `RecursoNoEncontradoException` | **404** |
| `ConflictoException` (duplicados, asiento ocupado, estado que no lo permite) | **409** |

### 6.1. API REST

| Método | Ruta | Descripción | Códigos de respuesta |
|---|---|---|---|
| GET | `/api/funciones` | Listar funciones, cada una con sus sillas disponibles | 200 |
| GET | `/api/funciones/{id}` | Consultar una función, con sus sillas disponibles | 200, 404 |
| POST | `/api/funciones` | Crear función | 201, 400, 409 |
| PUT | `/api/funciones/{id}` | Actualizar función | 200, 400, 404, 409 |
| DELETE | `/api/funciones/{id}` | Eliminar función | 204, 404 |
| GET | `/api/compras` | Listar compras | 200 |
| GET | `/api/compras/{id}` | Consultar una compra | 200, 404 |
| POST | `/api/compras` | Crear compra | 201, 400, 409 |
| POST | `/api/compras/{id}/confirmar` | Confirmar compra | 200, 404, 409 |
| POST | `/api/compras/{id}/cancelar` | Cancelar compra | 200, 404, 409 |
| POST | `/api/compras/{id}/pagar` | Pagar compra | 200, 402, 404, 409 |
| GET | `/api/resumen` | Resumen de ventas | 200 |
| GET | `/api/usuarios` | Listar usuarios | 200 |
| GET | `/api/usuarios/{id}` | Consultar un usuario | 200, 404 |
| POST | `/api/usuarios` | Crear usuario | 201, 400, 409 |
| PUT | `/api/usuarios/{id}` | Actualizar usuario | 200, 400, 404, 409 |
| DELETE | `/api/usuarios/{id}` | Eliminar usuario | 204, 404, 409 |

Qué significa cada código en la creación de una compra (`POST /api/compras`):

| Código | Causa |
|---|---|
| **201** | Compra creada en estado `PENDIENTE`. |
| **400** | Sin asientos, asiento repetido, más de 10 entradas, cliente o función inexistentes, función no disponible o con la venta cerrada, edad insuficiente, tipo de cliente sin definir, datos de confitería inválidos. |
| **409** | Alguno de los asientos ya está ocupado por otra compra no cancelada. |

Cuerpo de `POST /api/compras`:

```json
{
  "clienteId": 1,
  "funcionId": 1,
  "asientos": ["A1", "A2"],
  "detalles": [
    { "descripcion": "Palomitas grandes", "cantidad": 1, "precioUnitario": 12000, "subtotal": 12000 }
  ]
}
```

`detalles` es opcional. Cuerpo de `POST /api/usuarios`: `nombre`, `username`, `contrasena`, `rol` (`ADMINISTRADOR` o `USUARIO`), `edad` y `tipoCliente` (estos dos obligatorios para el rol `USUARIO`).

Cuerpo de `POST /api/funciones` y `PUT /api/funciones/{id}` (`estado` es `PROGRAMADA`, `CANCELADA` o `FINALIZADA`):

```json
{
  "peliculaId": 1,
  "salaId": 1,
  "fechaHora": "2026-12-05T14:00:00",
  "precioBase": 15000,
  "estado": "PROGRAMADA"
}
```

Respuesta de `GET /api/funciones/{id}` (cada elemento del listado y la respuesta de `POST`/`PUT` tienen la misma forma). `sillasDisponibles` excluye las sillas de las compras no canceladas (aquí `A1` y `A2`, vendidas en el ejemplo de la sección 2.7); `pelicula` y `sala` repiten el contenido de `peliculaTitulo` y `salaNombre`. Los ids y las fechas dependen de cada instalación:

```json
{
  "id": 1,
  "peliculaId": 1,
  "peliculaTitulo": "Interestelar",
  "pelicula": "Interestelar",
  "salaId": 1,
  "salaNombre": "Sala 1",
  "sala": "Sala 1",
  "tipoSala": "2D",
  "fechaHora": "2026-12-05T14:00:00",
  "precioBase": 15000.00,
  "estado": "PROGRAMADA",
  "sillasDisponibles": ["A3", "A4", "A5", "A6", "A7", "A8", "A9", "A10", "A11", "A12", "A13", "A14", "A15", "A16", "A17", "A18", "A19", "A20"]
}
```

### 6.2. Interfaz web (Thymeleaf)

| Módulo | Rutas |
|---|---|
| Inicio | `GET /` |
| Usuarios | `GET /usuarios` · `GET /usuarios/crear` · `POST /usuarios` · `GET /usuarios/editar/{id}` · `POST /usuarios/editar/{id}` · `POST /usuarios/eliminar/{id}` |
| Funciones | `GET /funciones` · `GET /funciones/crear` · `POST /funciones` · `GET /funciones/editar/{id}` · `POST /funciones/editar/{id}` · `POST /funciones/eliminar/{id}` |
| Compras | `GET /compras` · `GET /compras/crear` · `POST /compras` · `POST /compras/{id}/confirmar` · `POST /compras/{id}/cancelar` · `POST /compras/{id}/pagar` |
| Resumen | `GET /resumen` |

El listado `GET /funciones` muestra, además, las sillas disponibles de cada función.

---

## 7. Diagramas de clases

Los diagramas se dibujan con Mermaid. Se dividieron en dos para que sean legibles: el **diagrama A** muestra el dominio y los seis patrones; el **diagrama B** muestra cómo los servicios usan los puertos y cómo la persistencia los implementa.

### Diagrama A. Dominio y patrones

```mermaid
classDiagram
    direction TB

    %% ===================== DOMINIO: MODELO =====================
    class Usuario {
        -Long id
        -String nombre
        -String username
        -String contrasena
        -Rol rol
        -Integer edad
        -TipoCliente tipoCliente
    }
    class Rol {
        <<enumeration>>
        ADMINISTRADOR
        USUARIO
    }
    class TipoCliente {
        <<enumeration>>
        GENERAL
        ESTUDIANTE
        AFILIADO
    }
    class Pelicula {
        -Long id
        -String titulo
        -String sinopsis
        -Integer duracionMinutos
        -String clasificacion
        -String genero
        -String idioma
        -String formato
        -Boolean activa
    }
    class TipoSala {
        -Long id
        -String nombre
        -String descripcion
        -BigDecimal recargoFijo
    }
    class Sala {
        -Long id
        -String nombre
        -Integer capacidad
        -Integer filas
        -Integer columnas
        -Boolean activa
    }
    class Funcion {
        -Long id
        -LocalDateTime fechaHora
        -BigDecimal precioBase
        -String estado
    }
    class Compra {
        -Long id
        -EstadoCompra estado
        -LocalDateTime fechaCreacion
        -BigDecimal total
        +calcularTotal() BigDecimal
    }
    class EstadoCompra {
        <<enumeration>>
        PENDIENTE
        CONFIRMADA
        PAGADA
        CANCELADA
        UTILIZADA
    }
    class Entrada {
        -Long id
        -String codigoAsiento
        -BigDecimal precio
    }
    class DetalleCompra {
        -Long id
        -String descripcion
        -Integer cantidad
        -BigDecimal precioUnitario
        -BigDecimal subtotal
    }

    Usuario --> Rol
    Usuario --> TipoCliente
    Sala o-- TipoSala : recibe
    Funcion o-- Pelicula : recibe
    Funcion o-- Sala : recibe
    Compra o-- Usuario : cliente
    Compra o-- Funcion : recibe
    Compra --> EstadoCompra
    Compra "1" o-- "1..*" Entrada : recibe
    Compra "1" o-- "0..*" DetalleCompra : recibe

    %% ===================== PATRON BUILDER =====================
    class CompraBuilder {
        -Usuario cliente
        -Funcion funcion
        -List~Entrada~ entradas
        -List~DetalleCompra~ detalles
        -EstadoCompra estado
        +cliente(Usuario) CompraBuilder
        +funcion(Funcion) CompraBuilder
        +entradas(List~Entrada~) CompraBuilder
        +detalles(List~DetalleCompra~) CompraBuilder
        +estado(EstadoCompra) CompraBuilder
        +construir() Compra
    }
    CompraBuilder o-- Usuario : recibe
    CompraBuilder o-- Funcion : recibe
    CompraBuilder o-- Entrada : recibe
    CompraBuilder o-- DetalleCompra : recibe
    CompraBuilder ..> Compra : construye

    %% ===================== PATRON STRATEGY (tarifas) =====================
    class EstrategiaTarifa {
        <<interface>>
        +calcularPrecio(BigDecimal precioBase) BigDecimal
    }
    class TarifaGeneral
    class TarifaEstudiante
    class TarifaSocio
    class TarifaDiaCine
    EstrategiaTarifa <|.. TarifaGeneral
    EstrategiaTarifa <|.. TarifaEstudiante
    EstrategiaTarifa <|.. TarifaSocio
    EstrategiaTarifa <|.. TarifaDiaCine

    %% ===================== PATRON FACTORY METHOD (tipos de sala) =====================
    class TipoSalaFactory {
        <<abstract>>
        +crearTipoSala()* TipoSala
    }
    class TipoSala2DFactory
    class TipoSala3DFactory
    class TipoSalaVIPFactory
    TipoSalaFactory <|-- TipoSala2DFactory
    TipoSalaFactory <|-- TipoSala3DFactory
    TipoSalaFactory <|-- TipoSalaVIPFactory
    TipoSalaFactory ..> TipoSala : crea

    %% ===================== PATRON DECORATOR (confiteria) =====================
    class ProductoConfiteria {
        <<interface>>
        +getNombre() String
        +getPrecio() BigDecimal
    }
    class ProductoBase {
        -String nombre
        -BigDecimal precio
    }
    class DecoradorProducto {
        <<abstract>>
        #ProductoConfiteria producto
    }
    class ProductoAdicional {
        -String nombreAdicional
        -BigDecimal precioAdicional
    }
    class ProductoCatalogo {
        -Long id
        -String nombre
        -BigDecimal precio
    }
    ProductoConfiteria <|.. ProductoBase
    ProductoConfiteria <|.. DecoradorProducto
    DecoradorProducto <|-- ProductoAdicional
    DecoradorProducto o-- ProductoConfiteria : envuelve

    %% ===================== PATRON ADAPTER (pasarela de pago) =====================
    class PasarelaPago {
        <<interface>>
        +procesarPago(Long compraId, BigDecimal monto) boolean
    }
    class AdaptadorPasarelaPago {
        +procesarPago(Long compraId, BigDecimal monto) boolean
    }
    class PasarelaExternaSimulada {
        <<externa>>
        -BigDecimal LIMITE_COBRO
        +ejecutarCobro(String referencia, BigDecimal valor) String
    }
    PasarelaPago <|.. AdaptadorPasarelaPago
    AdaptadorPasarelaPago o-- PasarelaExternaSimulada : adapta

    %% ===================== PATRON CHAIN OF RESPONSIBILITY (validaciones) =====================
    class ValidadorCompraHandler {
        <<interface>>
        +setSiguiente(ValidadorCompraHandler)
        +validar(Compra)
    }
    class ValidadorCompraBase {
        <<abstract>>
        -ValidadorCompraHandler siguiente
        #validarSiguiente(Compra)
    }
    class ValidadorCompra
    class ValidadorFuncion {
        -int MINUTOS_CIERRE_VENTAS
    }
    class ValidadorCantidadEntradas {
        -int MAXIMO_ENTRADAS
    }
    class ValidadorDisponibilidadAsientos
    class ValidadorEdad
    class ValidadorEntrada {
        +validar(Entrada)
    }
    class ValidadorDetalleCompra {
        +validar(DetalleCompra)
    }
    class CadenaValidacionCompra {
        -ValidadorCompraHandler primerValidador
        +validar(Compra)
    }
    class DisponibilidadAsientos {
        <<interface>>
        +obtenerAsientosOcupados(Funcion) Set~String~
    }

    ValidadorCompraHandler <|.. ValidadorCompraBase
    ValidadorCompraBase <|-- ValidadorCompra
    ValidadorCompraBase <|-- ValidadorFuncion
    ValidadorCompraBase <|-- ValidadorCantidadEntradas
    ValidadorCompraBase <|-- ValidadorDisponibilidadAsientos
    ValidadorCompraBase <|-- ValidadorEdad
    ValidadorCompraBase o-- ValidadorCompraHandler : siguiente
    ValidadorCompra *-- ValidadorEntrada : crea y guarda
    ValidadorCompra *-- ValidadorDetalleCompra : crea y guarda
    ValidadorDisponibilidadAsientos o-- DisponibilidadAsientos : recibe
    CadenaValidacionCompra *-- ValidadorCompraHandler : crea el primero
    CadenaValidacionCompra ..> ValidadorCompra : arma la cadena
    CadenaValidacionCompra ..> ValidadorFuncion
    CadenaValidacionCompra ..> ValidadorCantidadEntradas
    CadenaValidacionCompra ..> ValidadorDisponibilidadAsientos
    CadenaValidacionCompra ..> ValidadorEdad

    %% ===================== EXCEPCIONES (mapeadas a HTTP) =====================
    class IllegalArgumentException {
        <<JDK>>
    }
    class RecursoNoEncontradoException
    class ConflictoException
    class PagoRechazadoException
    IllegalArgumentException <|-- RecursoNoEncontradoException : HTTP 404
    IllegalArgumentException <|-- ConflictoException : HTTP 409
    IllegalArgumentException <|-- PagoRechazadoException : HTTP 402
```

Dónde se reconoce cada patrón: **Builder** (`CompraBuilder`), **Factory Method** (`TipoSalaFactory` y sus hijas), **Decorator** (`DecoradorProducto` que envuelve un `ProductoConfiteria`), **Adapter** (`AdaptadorPasarelaPago` sobre `PasarelaExternaSimulada`), **Strategy** (`EstrategiaTarifa`) y **Chain of Responsibility** (`ValidadorCompraBase` que apunta a su `siguiente`).

### Diagrama B. Servicios, puertos e implementaciones

```mermaid
classDiagram
    direction TB

    %% Clases del dominio que se muestran solo como referencia (detalle en el diagrama A)
    class CompraBuilder
    class CadenaValidacionCompra
    class EstrategiaTarifa {
        <<interface>>
    }
    class TarifaGeneral
    class TarifaEstudiante
    class TarifaSocio
    class TarifaDiaCine
    class PasarelaPago {
        <<interface>>
    }
    class DisponibilidadAsientos {
        <<interface>>
        +obtenerAsientosOcupados(Funcion) Set~String~
    }

    %% ===================== PUERTOS: REPOSITORIOS (dominio) =====================
    class UsuarioRepositorio {
        <<interface>>
        +guardar(Usuario)
        +listarTodos() List~Usuario~
        +buscarPorId(Long) Optional~Usuario~
        +buscarPorUsername(String) Optional~Usuario~
        +eliminar(Long)
    }
    class PeliculaRepositorio {
        <<interface>>
        +guardar(Pelicula)
        +listarTodas() List~Pelicula~
        +buscarPorId(Long) Optional~Pelicula~
        +eliminar(Long)
    }
    class TipoSalaRepositorio {
        <<interface>>
        +guardar(TipoSala)
        +listarTodos() List~TipoSala~
        +buscarPorId(Long) Optional~TipoSala~
        +eliminar(Long)
    }
    class SalaRepositorio {
        <<interface>>
        +guardar(Sala)
        +listarTodas() List~Sala~
        +buscarPorId(Long) Optional~Sala~
        +eliminar(Long)
    }
    class FuncionRepositorio {
        <<interface>>
        +guardar(Funcion)
        +listarTodas() List~Funcion~
        +buscarPorId(Long) Optional~Funcion~
        +eliminar(Long)
    }
    class CompraRepositorio {
        <<interface>>
        +guardar(Compra)
        +listarTodas() List~Compra~
        +buscarPorId(Long) Optional~Compra~
    }
    class ProductoCatalogoRepositorio {
        <<interface>>
        +guardar(ProductoCatalogo) ProductoCatalogo
        +listarTodos() List~ProductoCatalogo~
        +buscarPorId(Long) Optional~ProductoCatalogo~
    }

    %% ===================== SERVICIOS =====================
    class UsuarioServicio {
        <<service>>
        +crear(Usuario) Usuario
        +actualizar(Long, Usuario) Usuario
        +listarTodos() List~Usuario~
        +buscarPorId(Long) Optional~Usuario~
        +eliminar(Long)
    }
    class FuncionServicio {
        <<service>>
        +crear(Funcion) Funcion
        +actualizar(Long, Funcion) Funcion
        +listarTodas() List~Funcion~
        +buscarPorId(Long) Optional~Funcion~
        +obtenerSillasDisponibles(Funcion) List~String~
        +eliminar(Long)
    }
    class CompraServicio {
        <<service>>
        +crear(clienteId, funcionId, entradas, detalles) Compra
        +confirmar(Long) Compra
        +cancelar(Long) Compra
        +listarTodas() List~Compra~
        +buscarPorId(Long) Optional~Compra~
        -seleccionarTarifa(Usuario, Funcion) EstrategiaTarifa
    }
    class PagoServicio {
        <<service>>
        +pagar(Long compraId) Compra
    }
    class ResumenServicio {
        <<service>>
        +obtenerResumen() Map
    }
    class ProductoCatalogoServicio {
        <<service>>
        +listarTodos() List~ProductoCatalogo~
        +buscarPorId(Long) Optional~ProductoCatalogo~
    }

    UsuarioServicio o-- UsuarioRepositorio : recibe
    FuncionServicio o-- FuncionRepositorio : recibe
    FuncionServicio o-- PeliculaRepositorio : recibe
    FuncionServicio o-- SalaRepositorio : recibe
    FuncionServicio o-- DisponibilidadAsientos : recibe
    CompraServicio o-- CompraRepositorio : recibe
    CompraServicio o-- UsuarioRepositorio : recibe
    CompraServicio o-- FuncionRepositorio : recibe
    CompraServicio *-- CadenaValidacionCompra : crea y guarda
    CompraServicio ..> DisponibilidadAsientos : se la pasa a la cadena
    CompraServicio ..> CompraBuilder : usa
    CompraServicio ..> EstrategiaTarifa : elige y usa
    CompraServicio ..> TarifaGeneral : crea
    CompraServicio ..> TarifaEstudiante : crea
    CompraServicio ..> TarifaSocio : crea
    CompraServicio ..> TarifaDiaCine : crea
    PagoServicio o-- CompraRepositorio : recibe
    PagoServicio o-- PasarelaPago : recibe
    ResumenServicio o-- CompraRepositorio : recibe
    ProductoCatalogoServicio o-- ProductoCatalogoRepositorio : recibe

    %% ===================== IMPLEMENTACIONES DE LOS PUERTOS (persistencia Postgres) =====================
    class UsuarioRepositorioPostgres
    class PeliculaRepositorioPostgres
    class TipoSalaRepositorioPostgres
    class SalaRepositorioPostgres
    class FuncionRepositorioPostgres
    class CompraRepositorioPostgres
    class ProductoCatalogoRepositorioPostgres
    class DisponibilidadAsientosPostgres

    UsuarioRepositorio <|.. UsuarioRepositorioPostgres
    PeliculaRepositorio <|.. PeliculaRepositorioPostgres
    TipoSalaRepositorio <|.. TipoSalaRepositorioPostgres
    SalaRepositorio <|.. SalaRepositorioPostgres
    FuncionRepositorio <|.. FuncionRepositorioPostgres
    CompraRepositorio <|.. CompraRepositorioPostgres
    ProductoCatalogoRepositorio <|.. ProductoCatalogoRepositorioPostgres
    DisponibilidadAsientos <|.. DisponibilidadAsientosPostgres

    CompraRepositorioPostgres o-- UsuarioRepositorio : recibe
    CompraRepositorioPostgres o-- FuncionRepositorio : recibe
```

---

## 8. Diagrama de componentes

Muestra la regla de arquitectura del proyecto: el **dominio no depende de Spring**; la configuración ensambla la pasarela de pago, la capa web solo usa los servicios, y la persistencia **implementa** los puertos que define el dominio. Cada flecha indica la interfaz que se usa u ofrece. La pasarela externa se dibuja como sistema externo, aunque su simulación (`PasarelaExternaSimulada`) vive en `dominio/pagos/externos/`.

```mermaid
flowchart LR

    %% ===================== ACTORES EXTERNOS =====================
    Navegador(["Navegador web"])
    ClienteAPI(["Cliente API REST<br/>curl / Postman / front externo"])
    PasarelaExt(["«external»<br/>Pasarela de pago externa (simulada)<br/>PasarelaExternaSimulada<br/>interfaz: ejecutarCobro(referencia, valor) → código"])

    %% ===================== CAPA WEB =====================
    subgraph WEB["Capa Web · Spring MVC"]
        CtrlMVC["«component»<br/>Controladores MVC<br/>Inicio · Usuarios · Funciones · Compras · Resumen"]
        CtrlREST["«component»<br/>Controladores REST<br/>/api/usuarios · /api/funciones<br/>/api/compras · /api/resumen"]
        Errores["«component»<br/>ManejadorErroresRest<br/>excepción → 400 / 402 / 404 / 409 + JSON error"]
        Vistas["«component»<br/>Vistas Thymeleaf y estáticos<br/>templates/ · static/"]
        DTOs["«component»<br/>DTOs<br/>Request / Respuesta"]
    end

    %% ===================== CAPA DE SERVICIOS =====================
    subgraph SERV["Capa de Servicios"]
        SUsuario["«component»<br/>UsuarioServicio"]
        SFuncion["«component»<br/>FuncionServicio<br/>crear · actualizar · sillas disponibles"]
        SCompra["«component»<br/>CompraServicio<br/>crear · confirmar · cancelar"]
        SPago["«component»<br/>PagoServicio<br/>pagar"]
        SResumen["«component»<br/>ResumenServicio<br/>obtenerResumen"]
        SProducto["«component»<br/>ProductoCatalogoServicio"]
    end

    %% ===================== DOMINIO (Java puro, sin Spring) =====================
    subgraph DOM["Dominio · Java puro, sin Spring"]
        Modelo["«component»<br/>Modelo de dominio<br/>Usuario · Pelicula · Sala · TipoSala · Funcion<br/>Compra · Entrada · DetalleCompra · EstadoCompra"]
        Builder["«component»<br/>Builder<br/>CompraBuilder"]
        Tarifas["«component»<br/>Strategy · Tarifas<br/>EstrategiaTarifa: General · Estudiante<br/>Socio · DiaCine"]
        Validaciones["«component»<br/>Chain of Responsibility · Validaciones<br/>CadenaValidacionCompra + validadores"]
        Confiteria["«component»<br/>Decorator · Confitería<br/>ProductoBase · ProductoAdicional"]
        Fabricas["«component»<br/>Factory Method · Fábricas<br/>TipoSala 2D · 3D · VIP"]
        Pagos["«component»<br/>Adapter · Pagos<br/>PasarelaPago + AdaptadorPasarelaPago"]
        Excepciones["«component»<br/>Excepciones<br/>Conflicto · RecursoNoEncontrado · PagoRechazado"]
        Puertos{{"«port»<br/>Puertos del dominio<br/>*Repositorio · DisponibilidadAsientos"}}
    end

    %% ===================== PERSISTENCIA =====================
    subgraph PERS["Persistencia · PostgreSQL"]
        Adaptadores["«component»<br/>Implementaciones de los puertos<br/>*RepositorioPostgres · DisponibilidadAsientosPostgres"]
        JPA["«component»<br/>Spring Data JPA<br/>*JpaRepository"]
        Entidades["«component»<br/>Entidades JPA<br/>*Entity"]
    end

    %% ===================== CONFIGURACIÓN =====================
    subgraph CFG["Configuración"]
        CargaInicial["«component»<br/>Carga de datos iniciales<br/>CommandLineRunner: tipos de sala,<br/>salas, películas, funciones, productos"]
        PagoCfg["«component»<br/>PasarelaPagoConfig<br/>ensambla el adaptador de pagos"]
        Jackson["«component»<br/>JacksonConfig"]
    end

    %% ===================== INFRAESTRUCTURA =====================
    Props[("application.properties")]
    Flyway["«component»<br/>Flyway<br/>db/migration V1–V7"]
    DB[("PostgreSQL<br/>cineandes")]

    %% ===================== RELACIONES: WEB =====================
    Navegador -->|"HTTP + HTML"| CtrlMVC
    ClienteAPI -->|"HTTP + JSON<br/>(interfaz ofrecida: API REST)"| CtrlREST
    CtrlMVC -->|renderiza| Vistas
    CtrlREST --> DTOs
    Errores -.->|"intercepta excepciones de"| CtrlREST

    CtrlMVC -->|"usa: crear · confirmar · cancelar · pagar · listar"| SERV
    CtrlMVC -->|"arma productos con ProductoConfiteria"| Confiteria
    CtrlMVC -.->|"acceso directo: UsuarioRepositorio,<br/>PeliculaRepositorio, SalaRepositorio"| Puertos
    CtrlREST -->|"usa: los servicios"| SERV

    %% ===================== RELACIONES: SERVICIOS =====================
    SERV -->|"necesita: *Repositorio<br/>y DisponibilidadAsientos"| Puertos
    SCompra -->|"usa: CompraBuilder.construir()"| Builder
    SCompra -->|"usa: EstrategiaTarifa.calcularPrecio()"| Tarifas
    SCompra -->|"usa: CadenaValidacionCompra.validar()"| Validaciones
    SPago -->|"usa: PasarelaPago.procesarPago()"| Pagos
    SERV -.->|"lanza"| Excepciones

    %% ===================== RELACIONES: DOMINIO =====================
    Validaciones -->|"necesita: DisponibilidadAsientos"| Puertos
    Builder --> Modelo
    Confiteria --> Modelo
    Pagos -->|"necesita: ejecutarCobro()"| PasarelaExt

    %% ===================== RELACIONES: PERSISTENCIA =====================
    Adaptadores -.->|"ofrece: implementa los puertos"| Puertos
    Adaptadores --> JPA
    JPA --> Entidades
    JPA -->|JDBC| DB
    Flyway -->|migraciones| DB

    %% ===================== RELACIONES: CONFIGURACIÓN =====================
    CargaInicial -->|"guarda datos vía"| Puertos
    CargaInicial -->|"crea tipos de sala con"| Fabricas
    PagoCfg -.->|"crea y conecta"| Pagos
    PagoCfg -.->|"crea"| PasarelaExt
    Props -.->|"conexión, Flyway, Hibernate"| DB

    %% ===================== ESTILOS =====================
    classDef comp fill:#e8f1ff,stroke:#3b6fb6,color:#111,stroke-width:1px
    classDef puerto fill:#fff4d6,stroke:#c28a00,color:#111,stroke-width:1px
    classDef externo fill:#eeeeee,stroke:#666666,color:#111,stroke-width:1px
    classDef bd fill:#e3f6e8,stroke:#2e8b57,color:#111,stroke-width:1px

    class CtrlMVC,CtrlREST,Errores,Vistas,DTOs,SUsuario,SFuncion,SCompra,SPago,SResumen,SProducto,Modelo,Builder,Tarifas,Validaciones,Confiteria,Fabricas,Pagos,Excepciones,Adaptadores,JPA,Entidades,CargaInicial,PagoCfg,Jackson,Flyway comp
    class Puertos puerto
    class Navegador,ClienteAPI,PasarelaExt externo
    class DB,Props bd

    style WEB fill:#f7f9fc,stroke:#3b6fb6,color:#111
    style SERV fill:#f7f9fc,stroke:#3b6fb6,color:#111
    style DOM fill:#fffdf5,stroke:#c28a00,color:#111
    style PERS fill:#f4fbf6,stroke:#2e8b57,color:#111
    style CFG fill:#f5f5f5,stroke:#888888,color:#111
```

---

## 9. Diagrama de base de datos

Corresponde al esquema que dejan las migraciones `V1` a `V7` en `src/main/resources/db/migration/`:

| Migración | Contenido |
|---|---|
| `V1__crear_usuarios.sql` | Tabla `usuarios` |
| `V2__crear_peliculas_salas_funciones.sql` | Tablas `peliculas`, `tipos_sala`, `salas`, `funciones` (con claves foráneas y restricción de una función por sala y hora) |
| `V3__crear_compras.sql` | Tablas `compras`, `entradas`, `detalles_compra` |
| `V4__agregar_datos_cliente_usuarios.sql` | Agrega `edad` y `tipo_cliente` a `usuarios` |
| `V5__crear_productos_confiteria.sql` | Crea `productos_confiteria` y quita `tipo_cliente` y `edad_cliente` de `compras` (ahora viven en `usuarios`) |
| `V6__limitar_capacidad_salas.sql` | Baja a 20 la capacidad de las salas que tuvieran más y agrega la restricción `chk_salas_capacidad_maxima` (`capacidad <= 20`) |
| `V7__cambiar_recargo_sala_a_valor_fijo.sql` | Renombra `tipos_sala.recargo_porcentaje` a `recargo_fijo`, lo amplía a `NUMERIC(12,2)` y asigna $0 (2D), $10.000 (3D) y $20.000 (VIP) |

```mermaid
erDiagram
    USUARIOS {
        BIGINT id PK
        VARCHAR(100) nombre
        VARCHAR(50) username UK
        VARCHAR(255) contrasena
        VARCHAR(30) rol
        INTEGER edad
        VARCHAR(20) tipo_cliente
    }

    PELICULAS {
        BIGINT id PK
        VARCHAR(150) titulo
        TEXT sinopsis
        INTEGER duracion_minutos
        VARCHAR(20) clasificacion
        VARCHAR(60) genero
        VARCHAR(40) idioma
        VARCHAR(20) formato
        BOOLEAN activa
    }

    TIPOS_SALA {
        BIGINT id PK
        VARCHAR(50) nombre UK
        TEXT descripcion
        NUMERIC recargo_fijo
    }

    SALAS {
        BIGINT id PK
        VARCHAR(50) nombre UK
        INTEGER capacidad
        INTEGER filas
        INTEGER columnas
        BIGINT tipo_sala_id FK
        BOOLEAN activa
    }

    FUNCIONES {
        BIGINT id PK
        BIGINT pelicula_id FK
        BIGINT sala_id FK
        TIMESTAMP fecha_hora
        NUMERIC precio_base
        VARCHAR(20) estado
    }

    COMPRAS {
        BIGINT id PK
        BIGINT cliente_id FK
        BIGINT funcion_id FK
        VARCHAR(20) estado
        TIMESTAMP fecha_creacion
        NUMERIC total
    }

    ENTRADAS {
        BIGINT id PK
        BIGINT compra_id FK
        VARCHAR(10) codigo_asiento
        NUMERIC precio
    }

    DETALLES_COMPRA {
        BIGINT id PK
        BIGINT compra_id FK
        VARCHAR(150) descripcion
        INTEGER cantidad
        NUMERIC precio_unitario
        NUMERIC subtotal
    }

    PRODUCTOS_CONFITERIA {
        BIGINT id PK
        VARCHAR(100) nombre
        NUMERIC precio
    }

    TIPOS_SALA ||--o{ SALAS : "clasifica"
    SALAS ||--o{ FUNCIONES : "aloja"
    PELICULAS ||--o{ FUNCIONES : "se proyecta en"
    USUARIOS ||--o{ COMPRAS : "realiza (cliente_id)"
    FUNCIONES ||--o{ COMPRAS : "es comprada en"
    COMPRAS ||--|{ ENTRADAS : "contiene"
    COMPRAS ||--o{ DETALLES_COMPRA : "detalla"
```

Restricciones de `salas`: `capacidad <= filas * columnas` (V2) y `capacidad <= 20` (V6). `tipos_sala.recargo_fijo` es un valor en pesos con 2 decimales y no admite valores negativos.

---

## 10. Reglas de negocio y decisiones de diseño

### 10.1. Reglas de la venta

| Regla | Valor | Dónde se implementa | Error |
|---|---|---|---|
| Máximo de entradas por compra | **10** | `ValidadorCantidadEntradas` | 400 |
| Mínimo de entradas por compra | 1 | `ValidadorCompra` | 400 |
| La función debe estar `PROGRAMADA` | — | `ValidadorFuncion` | 400 |
| Cierre de la venta | **15 minutos** antes del inicio | `ValidadorFuncion` | 400 |
| Un asiento no puede repetirse en la misma compra | — | `ValidadorDisponibilidadAsientos` | 400 |
| No se venden asientos ya ocupados (compras no canceladas) | — | `ValidadorDisponibilidadAsientos` + `DisponibilidadAsientosPostgres` | 409 |
| Clasificación por edad | `TP` desde 0 años, `12+` desde 12 años | `ValidadorEdad` | 400 |
| La compra necesita cliente, función, estado y tipo de cliente | — | `ValidadorCompra` | 400 |
| Cada producto de confitería debe tener cantidad > 0 y subtotal = cantidad × precio unitario | — | `ValidadorDetalleCompra` | 400 |
| Capacidad de una sala | Entre 1 y **20 sillas** | `FuncionServicio.validarCapacidadSala` (al crear o actualizar una función) y la restricción `chk_salas_capacidad_maxima` (V6) | 400 |

Al cancelar una compra, sus asientos quedan libres de nuevo (la consulta de ocupados ignora las compras `CANCELADA`). Esa misma consulta alimenta la lista de sillas disponibles, que vuelve a mostrar el asiento liberado.

### 10.2. Recargo de sala y tarifas

El precio de cada entrada se calcula en `CompraServicio.crear` en dos pasos: primero se **suma el recargo fijo del tipo de sala** al precio base de la función y luego se **aplica la tarifa** a ese valor; el resultado se redondea a 2 decimales (`HALF_UP`).

```text
precio de la entrada = tarifa( precioBase + recargoFijo )
```

| Tipo de sala | Recargo fijo |
|---|---|
| 2D | $0 |
| 3D | $10.000 |
| VIP | $20.000 |

La tarifa se elige en `CompraServicio.seleccionarTarifa`, en este orden de prioridad, y se aplica por igual a todas las entradas de la compra. Como se aplica después del recargo, los descuentos también rebajan el recargo:

| Prioridad | Condición | Estrategia | Precio |
|---|---|---|---|
| 1 | La función es un **martes** | `TarifaDiaCine` | 70 % (30 % de descuento) |
| 2 | Cliente `ESTUDIANTE` | `TarifaEstudiante` | 85 % (15 % de descuento) |
| 3 | Cliente `AFILIADO` (socio) | `TarifaSocio` | 90 % (10 % de descuento) |
| 4 | Cualquier otro | `TarifaGeneral` | 100 % (sin descuento) |

Ejemplo: Coco en la Sala VIP (base $20.000) un martes cuesta ($20.000 + $20.000) × 70 % = **$28.000** por entrada; la misma función en otro día, para un cliente estudiante, cuesta $40.000 × 85 % = **$34.000**.

El **total** de la compra es la suma de las entradas más el subtotal de cada producto de confitería.

### 10.3. Estados de la compra

| Desde | Acción | Hacia | Si no se cumple |
|---|---|---|---|
| — | Crear | `PENDIENTE` | — |
| `PENDIENTE` | Confirmar | `CONFIRMADA` | 409 |
| `PENDIENTE` o `CONFIRMADA` | Cancelar | `CANCELADA` | 409 |
| `CONFIRMADA` | Pagar | `PAGADA` | 409 |

Una compra `CANCELADA`, `PAGADA` o `UTILIZADA` no puede confirmarse, y solo una compra `CONFIRMADA` puede pagarse. Las transiciones se controlan con el enum `EstadoCompra` y comprobaciones en `CompraServicio` y `PagoServicio`; **no se usó el patrón State**. El estado `UTILIZADA` está previsto en el modelo y en el resumen, pero ninguna ruta lo asigna todavía.

### 10.4. Pago

`PagoServicio.pagar` exige una compra `CONFIRMADA` y se ejecuta dentro de una transacción. La pasarela simulada responde `00` (aprobado) si el valor es mayor que 0 y no supera **$1.000.000**; `05` si el valor es inválido y `51` si supera el límite. Cualquier código distinto de `00` produce **402** y la compra no cambia de estado. Un cobro aprobado en la pasarela no puede deshacerse si luego fallara el guardado.

### 10.5. Resumen

`GET /api/resumen` devuelve `totalCompras`, `comprasPagadas`, `entradasVendidas` e `ingresos`. Una compra cuenta como vendida si está `PAGADA` o `UTILIZADA` (para usarla tuvo que pagarse).

### 10.6. Decisiones de diseño

- **El dominio no importa Spring.** Los servicios (`@Service`) y los controladores están fuera de `dominio/`. El ensamblaje de la pasarela está en `PasarelaPagoConfig`.
- **Puertos y adaptadores para la persistencia.** El dominio define `*Repositorio` y `DisponibilidadAsientos`; PostgreSQL los implementa en `persistencia/`. Cambiar de base de datos no toca el dominio.
- **La edad y el tipo de cliente viven en el usuario**, no en la compra. La solicitud de compra solo indica el cliente; `ValidadorEdad` toma la edad del usuario y la compara con la clasificación de la película.
- **Las excepciones del dominio extienden `IllegalArgumentException`.** Así los controladores MVC, que ya capturan esa excepción, siguen funcionando, y la API REST distingue 404, 409 y 402 con un único manejador (`ManejadorErroresRest`, solo para `@RestController`).
- **Datos iniciales fuera del dominio**, en clases `@Configuration` y con comprobación previa para no duplicarlos.
- **Esquema controlado por Flyway**; Hibernate solo valida (`ddl-auto=validate`).
- **El recargo de sala es un valor fijo en pesos**, no un porcentaje (migración `V7`), y se suma al precio base antes de aplicar la tarifa.
- **Límite de 20 sillas por sala**, comprobado en `FuncionServicio` y garantizado también por una restricción de la base de datos (`V6`).
- **Controladores delgados**: convierten DTO a objetos de dominio y delegan en los servicios.

---

## 11. Aportes por integrante

| Integrante | Aportes |
|---|---|
| **Javier Buitrago** | Proyecto base; persistencia y validaciones de compras; módulo de compras con estrategia de tarifas; creación, consulta, confirmación y cancelación de compras; implementacion de patrones; resumen de ventas; API REST de usuarios; migraciones iniciales con Flyway; adaptadores PostgreSQL para usuarios, películas, salas, tipos de sala y funciones. |
| **Joshua Riaño** | API REST de funciones (CRUD); redacción del README; manejo de errores de la API (errores HTTPS); Creacion de diagramas (Diagrama de clases, base de datos, componentes); Conexion con la base de datos. |

---

## 12. Reflexión

**¿Qué patrón fue el más útil?** El **Strategy** de las tarifas: cada regla de precio quedó en una clase de pocas líneas y `CompraServicio` solo elige cuál usar. Agregar una tarifa nueva es crear una clase y añadir una condición en `seleccionarTarifa`; el cálculo existente no es necesario tocarlo.

**¿Cuál fue el más difícil?** El **Chain of Responsibility**, porque cada eslabón debe acordarse de llamar a `validarSiguiente`, el orden importa (la edad se comprueba al final, tras confirmar que los asientos están libres) y había que decidir qué excepción lanzar en cada caso para obtener el código HTTP correcto (400 frente a 409).

**¿Qué haríamos distinto?** reemplazaríamos el `if/else` de `seleccionarTarifa` por una lista de reglas.

---

*Modelos de Programación — Proyecto final, Caso B (CineAndes)*
