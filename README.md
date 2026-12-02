# CineAndes

Sistema de gestión para una cadena de cines, desarrollado con Java, Spring Boot, PostgreSQL y Thymeleaf.

El proyecto busca administrar usuarios, películas, salas, funciones y compras de entradas, aplicando principios de diseño orientado a objetos y patrones de diseño.

Actualmente se encuentra en desarrollo. Se está construyendo progresivamente, comenzando por la persistencia de datos y los módulos de administración, para posteriormente implementar el proceso completo de compra de entradas.

---

## 1. Tecnologías utilizadas

| Tecnología | Uso |
|---|---|
| Java 21 | Lenguaje de programación |
| Spring Boot 4.2.0 | Framework principal |
| Maven | Gestión de dependencias y construcción |
| PostgreSQL 16 | Base de datos |
| Spring Data JPA | Persistencia y acceso a datos |
| Hibernate | Mapeo objeto-relacional |
| Flyway | Migraciones y creación de tablas |
| Thymeleaf | Vistas HTML del sistema |
| HTML y CSS | Interfaz de usuario |

## 2. Arquitectura del proyecto

El proyecto está organizado en diferentes capas para separar las responsabilidades:

- **dominio:** contiene las clases que representan los conceptos del negocio, sus interfaces y las reglas principales.
- **servicios:** contiene la lógica de negocio y coordina las operaciones.
- **persistencia:** contiene la implementación de acceso a PostgreSQL mediante JPA y Hibernate.
- **web:** contiene los controladores, las vistas y los DTO utilizados por la aplicación.
- **config:** contiene la configuración de Spring Boot y la inicialización de los datos iniciales.

La arquitectura busca mantener el dominio independiente de Spring Boot y de la tecnología utilizada para almacenar los datos.

### Estructura general

```text
src/
├── main/
│   ├── java/com/cineandes/
│   │   ├── config/
│   │   ├── dominio/
│   │   │   ├── funciones/
│   │   │   ├── peliculas/
│   │   │   ├── repositorios/
│   │   │   ├── salas/
│   │   │   └── usuarios/
│   │   ├── persistencia/
│   │   │   └── postgres/
│   │   │       ├── adaptadores/
│   │   │       ├── entidades/
│   │   │       └── repositorios/
│   │   ├── servicios/
│   │   └── web/
│   │       ├── controladores/
│   │       └── dto/
│   └── resources/
│       ├── db/
│       │   └── migration/
│       ├── static/
│       │   └── css/
│       ├── templates/
│       │   ├── fragments/
│       │   ├── funciones/
│       │   └── usuarios/
│       └── application.properties
└── test/
```

## 3. Funcionalidades implementadas

### 3.1. Gestión de usuarios

Se implementó un CRUD de usuarios que permite:

- Registrar usuarios.
- Consultar todos los usuarios.
- Consultar un usuario por su identificador.
- Editar usuarios.
- Eliminar usuarios.
- Validar los datos y evitar nombres de usuario duplicados.
- Proteger la existencia del último administrador.

Los usuarios tienen los siguientes roles:

- ADMINISTRADOR
- USUARIO

Este módulo cuenta con dos formas de interacción:

**Interfaz web:**
- `/usuarios`
- `/usuarios/crear`
- `/usuarios/editar/{id}`

**API REST:**
- `GET /api/usuarios`
- `GET /api/usuarios/{id}`
- `POST /api/usuarios`
- `PUT /api/usuarios/{id}`
- `DELETE /api/usuarios/{id}`

### 3.2. Gestión de funciones

Se está implementando el CRUD de funciones.

Una función relaciona tres elementos principales:

- Una película.
- Una sala.
- Una fecha y hora de proyección.

También contiene un precio base y un estado.

Los estados disponibles son:

- PROGRAMADA
- CANCELADA
- FINALIZADA

Actualmente se cuenta con:

- Listado de funciones.
- Formulario para crear funciones.
- Formulario para editar funciones.
- Eliminación de funciones.
- Validación de datos.
- Validación para evitar dos funciones en la misma sala a la misma hora.

La interfaz web está disponible en:

- `/funciones`
- `/funciones/crear`
- `/funciones/editar/{id}`

La API REST de funciones está pendiente.

### 3.3. Datos iniciales

Las películas, los tipos de sala, las salas y las funciones iniciales se crean mediante clases de configuración de Spring Boot.

No se implementará un CRUD administrativo para películas, salas ni tipos de sala.

Estos datos se inicializan automáticamente cuando se ejecuta la aplicación y las tablas correspondientes todavía no contienen información.

Actualmente se cargan:

**Tipos de sala:**
- 2D.
- 3D.
- VIP.

**Salas:**
- Sala 1: 100 puestos, tipo 2D.
- Sala 2: 80 puestos, tipo 3D.
- Sala VIP: 30 puestos, tipo VIP.

**Películas:**
- Interestelar.
- El origen.
- Coco.
- Avatar.

**Funciones:**
Se crean cuatro funciones de ejemplo, relacionando las películas y las salas anteriores.

Las clases responsables de esta inicialización se encuentran en:

```text
config/
├── DatosInicialesConfig.java
├── PeliculasInicialesConfig.java
├── SalasInicialesConfig.java
└── FuncionesInicialesConfig.java
```

También se implementaron fábricas para crear los tipos de sala:

```text
dominio/salas/fabricas/
├── TipoSalaFactory.java
├── TipoSala2DFactory.java
├── TipoSala3DFactory.java
└── TipoSalaVIPFactory.java
```

## 4. Patrones de diseño seleccionados

El proyecto contempla la implementación de seis patrones de diseño, integrados en los casos de uso del sistema.

| Patrón | Aplicación prevista |
|---|---|
| Builder | Construcción de compras con diferentes datos opcionales. |
| Factory Method | Creación de diferentes tipos de sala. |
| Decorator | Composición y personalización de combos de confitería. |
| Strategy | Cálculo de precios según el tipo de cliente o promoción. |
| Chain of Responsibility | Validaciones necesarias antes de realizar una compra. |
| Adapter | Adaptación de la comunicación con una pasarela de pago externa simulada. |

El patrón Factory Method ya cuenta con una implementación funcional para la creación de tipos de sala.

Los demás patrones se integrarán conforme se desarrolle el módulo de compras.

Además, se utilizarán estados y transiciones para controlar el ciclo de vida de las compras, sin implementar necesariamente el patrón State.

## 5. Base de datos

La aplicación utiliza PostgreSQL.

Las tablas se crean mediante migraciones administradas por Flyway.

Migraciones actuales:

```text
src/main/resources/db/migration/
├── V1__crear_usuarios.sql
└── V2__crear_peliculas_salas_funciones.sql
```

La primera migración crea la tabla de usuarios.

La segunda crea las tablas:

- peliculas
- tipos_sala
- salas
- funciones

Las relaciones entre estas tablas se implementan mediante claves foráneas.

Hibernate utiliza la opción `ddl-auto=validate`, por lo que verifica que las entidades coincidan con las tablas existentes, sin encargarse de crearlas.

---

# 6. Instalación y ejecución

## 6.1. Requisitos previos

Antes de clonar el proyecto, se deben instalar:

1. Java JDK 21.
2. Apache Maven 3.8.7 o superior.
3. PostgreSQL 16 o superior.
4. Git.

Se pueden verificar las instalaciones con:

```bash
java -version
mvn -version
psql --version
git --version
```

Es importante que Java 21 sea la versión utilizada por Maven.

## 6.2. Clonar el repositorio

Clonar el repositorio desde GitHub:

```bash
git clone URL_DEL_REPOSITORIO
```

Entrar al directorio del proyecto:

```bash
cd cineandes
```

> Reemplazar `URL_DEL_REPOSITORIO` por la dirección real del repositorio.

## 6.3. Crear la base de datos en Linux

Iniciar sesión en PostgreSQL como administrador:

```bash
sudo -u postgres psql
```

Crear el usuario de la aplicación:

```sql
CREATE USER cineandes_app WITH PASSWORD '1234';
```

Crear la base de datos:

```sql
CREATE DATABASE cineandes OWNER cineandes_app;
```

Salir de PostgreSQL:

```sql
\q
```

Comprobar la conexión:

```bash
psql -h localhost -U cineandes_app -d cineandes
```

El sistema solicitará la contraseña configurada anteriormente.

## 6.4. Crear la base de datos en Windows

Abrir PowerShell o CMD y ejecutar:

```bash
psql -U postgres
```

Ingresar la contraseña del usuario administrador de PostgreSQL.

Crear el usuario:

```sql
CREATE USER cineandes_app WITH PASSWORD '1234';
```

Crear la base de datos:

```sql
CREATE DATABASE cineandes OWNER cineandes_app;
```

Salir:

```sql
\q
```

Comprobar la conexión:

```bash
psql -h localhost -U cineandes_app -d cineandes
```

Si Windows no reconoce el comando `psql`, se debe agregar la carpeta `bin` de PostgreSQL a la variable de entorno `PATH` o ejecutar `psql.exe` desde su directorio de instalación.

## 6.5. Configurar la conexión de PostgreSQL

Abrir el archivo:

```text
src/main/resources/application.properties
```

Configurar las credenciales de la base de datos:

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

Si se utiliza otra contraseña, se debe modificar `spring.datasource.password` para que coincida con la contraseña del usuario de PostgreSQL.

**Importante:** las credenciales anteriores son de ejemplo para desarrollo local. No se deben publicar contraseñas reales en el repositorio.

## 6.6. Ejecutar la aplicación

Desde la raíz del proyecto, ejecutar:

```bash
mvn clean install
```

Si la construcción termina correctamente, iniciar Spring Boot:

```bash
mvn spring-boot:run
```

También se puede ejecutar desde IntelliJ IDEA o Spring Tool Suite iniciando la clase principal de CineAndes.

## 6.7. Inicialización automática de la base de datos

Este paso es especialmente importante para quien clone el proyecto por primera vez.

**No es necesario ejecutar manualmente los archivos SQL ni las clases de configuración.**

Al iniciar la aplicación, Spring Boot realiza el siguiente proceso:

1. Se conecta a PostgreSQL utilizando las credenciales de `application.properties`.
2. Flyway revisa las migraciones pendientes.
3. Flyway ejecuta las migraciones y crea las tablas necesarias.
4. Hibernate valida que las entidades correspondan con las tablas.
5. Se ejecutan las clases de configuración que inicializan los datos de ejemplo.
6. Se crean los tipos de sala, las películas, las salas y las funciones iniciales.

Las clases de configuración comprueban si existen datos antes de insertarlos, evitando volver a cargar los registros iniciales en cada ejecución.

Por esta razón, **la primera ejecución debe realizarse con una base de datos vacía y accesible**.

Si las tablas ya existen, pero se eliminaron sus registros, se debe tener presente que las clases de inicialización solo vuelven a insertar los datos cuando se cumplen sus respectivas condiciones.

## 6.8. Acceder a la aplicación

Cuando Spring Boot indique que inició correctamente, abrir:

```text
http://localhost:8080
```

Rutas principales:

| Módulo | Ruta |
|---|---|
| Inicio | `/` |
| Listar usuarios | `/usuarios` |
| Crear usuario | `/usuarios/crear` |
| Listar funciones | `/funciones` |
| Crear función | `/funciones/crear` |
| API de usuarios | `/api/usuarios` |
| API de funciones | Pendiente |

La navegación principal también permite acceder rápidamente a los módulos de usuarios y funciones.

---

# 7. Estado actual del desarrollo

## Implementado

- [x] Proyecto Spring Boot y Maven.
- [x] Conexión con PostgreSQL.
- [x] Migraciones iniciales con Flyway.
- [x] Arquitectura por capas.
- [x] Separación entre dominio y persistencia.
- [x] Entidades JPA y repositorios.
- [x] Adaptadores PostgreSQL para usuarios, películas, salas, tipos de sala y funciones.
- [x] Inicialización automática de datos.
- [x] Patrón Factory Method para tipos de sala.
- [x] CRUD web de usuarios.
- [x] API REST de usuarios.
- [x] CRUD web de funciones.
- [x] Interfaz Thymeleaf con estilos CSS.
- [x] Navegación principal entre módulos.
- [x] Validaciones iniciales de usuarios y funciones.

## Pendiente

- [ ] API REST de funciones.
- [ ] Diseño del dominio de compras.
- [ ] Implementación del patrón Builder.
- [ ] Implementación del patrón Decorator.
- [ ] Implementación del patrón Strategy.
- [ ] Implementación de Chain of Responsibility.
- [ ] Implementación del patrón Adapter para pagos.
- [ ] Consulta de disponibilidad de funciones y asientos.
- [ ] Registro de compras y selección de asientos.
- [ ] Selección y composición de combos.
- [ ] Validación de edad según clasificación de la película.
- [ ] Validación de límites de entradas por compra.
- [ ] Confirmación y cancelación de compras.
- [ ] Simulación del pago mediante una pasarela externa.
- [ ] Consulta de compras.
- [ ] Resumen de compras, entradas e ingresos.
- [ ] Pruebas de los casos de uso y reglas de negocio.
- [ ] Documentación final de patrones, rutas y reglas.
- [ ] Diagramas de clases y componentes en Mermaid.
- [ ] README y documentación final de entrega.

---

# 8. Reglas de negocio previstas

Durante el desarrollo del módulo de compras se deben garantizar las siguientes reglas:

- No se pueden vender asientos que ya estén ocupados o vendidos.
- No se puede superar la capacidad de la sala.
- Debe existir un límite máximo de entradas por compra.
- No se pueden vender entradas para funciones que ya comenzaron.
- Las ventas deben cerrarse algunos minutos antes del inicio de la función.
- Se debe validar la edad del cliente frente a la clasificación de la película.
- Una compra cancelada o utilizada no puede confirmarse ni pagarse.
- Los estados de las compras deben respetar las transiciones permitidas.
- Los pagos se realizarán mediante una pasarela externa simulada.

---

# 9. Objetivo final

El objetivo es construir un sistema funcional de gestión de una cadena de cines que permita administrar usuarios y funciones, consultar disponibilidad, realizar compras de entradas, seleccionar asientos y combos, aplicar diferentes estrategias de precios, procesar pagos simulados y consultar estadísticas de ventas.

Además de cumplir los requisitos funcionales, se busca demostrar la aplicación práctica de patrones de diseño, una arquitectura organizada y una separación clara de responsabilidades.

El desarrollo se realizará progresivamente, verificando la compilación y el funcionamiento de cada módulo antes de avanzar al siguiente.

# 10. Diagramas

## Diagrama de clases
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
        -BigDecimal recargoPorcentaje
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
    Sala --> TipoSala
    Funcion --> Pelicula
    Funcion --> Sala
    Compra --> Usuario : cliente
    Compra --> Funcion
    Compra --> EstadoCompra
    Compra "1" *-- "*" Entrada
    Compra "1" *-- "*" DetalleCompra

    %% ===================== PATRÓN BUILDER =====================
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
    CompraBuilder ..> Compra : construye

    %% ===================== PATRÓN STRATEGY (tarifas) =====================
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

    %% ===================== PATRÓN FACTORY METHOD (tipos de sala) =====================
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

    %% ===================== PATRÓN DECORATOR (confitería) =====================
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
    DecoradorProducto o--> ProductoConfiteria : envuelve

    %% ===================== PATRÓN CHAIN OF RESPONSIBILITY (validaciones) =====================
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
    ValidadorCompraBase o--> ValidadorCompraHandler : siguiente
    ValidadorCompra --> ValidadorEntrada
    ValidadorCompra --> ValidadorDetalleCompra
    ValidadorDisponibilidadAsientos --> DisponibilidadAsientos
    CadenaValidacionCompra --> ValidadorCompraHandler : primerValidador
    CadenaValidacionCompra ..> ValidadorCompra : arma la cadena
    CadenaValidacionCompra ..> ValidadorFuncion
    CadenaValidacionCompra ..> ValidadorCantidadEntradas
    CadenaValidacionCompra ..> ValidadorDisponibilidadAsientos
    CadenaValidacionCompra ..> ValidadorEdad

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
        +crear(Usuario) Usuario
        +actualizar(Long, Usuario) Usuario
        +listarTodos() List~Usuario~
        +buscarPorId(Long) Optional~Usuario~
        +eliminar(Long)
    }
    class FuncionServicio {
        +crear(Funcion) Funcion
        +actualizar(Long, Funcion) Funcion
        +listarTodas() List~Funcion~
        +buscarPorId(Long) Optional~Funcion~
        +eliminar(Long)
    }
    class CompraServicio {
        +crear(...) Compra
        +confirmar(Long) Compra
        +cancelar(Long) Compra
        +listarTodas() List~Compra~
        +buscarPorId(Long) Optional~Compra~
        -seleccionarTarifa(Usuario, Funcion) EstrategiaTarifa
    }
    class ProductoCatalogoServicio {
        +listarTodos() List~ProductoCatalogo~
        +buscarPorId(Long) Optional~ProductoCatalogo~
    }

    UsuarioServicio --> UsuarioRepositorio
    FuncionServicio --> FuncionRepositorio
    FuncionServicio --> PeliculaRepositorio
    FuncionServicio --> SalaRepositorio
    CompraServicio --> CompraRepositorio
    CompraServicio --> UsuarioRepositorio
    CompraServicio --> FuncionRepositorio
    CompraServicio --> CadenaValidacionCompra
    CompraServicio ..> CompraBuilder
    CompraServicio ..> EstrategiaTarifa
    ProductoCatalogoServicio --> ProductoCatalogoRepositorio

    %% ===================== ADAPTADORES (persistencia Postgres) =====================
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

    CompraRepositorioPostgres --> UsuarioRepositorio
    CompraRepositorioPostgres --> FuncionRepositorio
```
## Diagrama de componentes
```mermaid
flowchart TB

    %% ===================== ACTORES EXTERNOS =====================
    Navegador(["Navegador web"])
    ClienteAPI(["Cliente API REST<br/>Postman / front externo"])

    %% ===================== CAPA WEB =====================
    subgraph WEB["Capa Web · Spring MVC"]
        CtrlMVC["«component»<br/>Controladores MVC<br/>Inicio · Usuarios · Funciones · Compras"]
        CtrlREST["«component»<br/>Controladores REST<br/>/api/usuarios · /api/funciones · /api/compras"]
        Vistas["«component»<br/>Vistas Thymeleaf y estáticos<br/>templates/ · static/"]
        DTOs["«component»<br/>DTOs<br/>Request / Respuesta"]
    end

    %% ===================== CAPA DE SERVICIOS =====================
    subgraph SERV["Capa de Servicios"]
        SUsuario["«component»<br/>UsuarioServicio"]
        SFuncion["«component»<br/>FuncionServicio"]
        SCompra["«component»<br/>CompraServicio"]
        SProducto["«component»<br/>ProductoCatalogoServicio"]
    end

    %% ===================== DOMINIO =====================
    subgraph DOM["Dominio"]
        Modelo["«component»<br/>Modelo de dominio<br/>Usuario · Pelicula · Sala · TipoSala<br/>Funcion · Compra · Entrada · DetalleCompra"]
        Builder["«component»<br/>Builder<br/>CompraBuilder"]
        Tarifas["«component»<br/>Tarifas · Strategy<br/>General · Estudiante · Socio · DiaCine"]
        Validaciones["«component»<br/>Validaciones · Chain of Responsibility<br/>CadenaValidacionCompra + validadores"]
        Confiteria["«component»<br/>Confitería · Decorator<br/>ProductoBase · ProductoAdicional"]
        Fabricas["«component»<br/>Fábricas · Factory Method<br/>TipoSala 2D · 3D · VIP"]
        Puertos{{"«port»<br/>Puertos del dominio<br/>*Repositorio · DisponibilidadAsientos"}}
    end

    %% ===================== PERSISTENCIA =====================
    subgraph PERS["Persistencia · PostgreSQL"]
        Adaptadores["«component»<br/>Adaptadores<br/>*RepositorioPostgres · DisponibilidadAsientosPostgres"]
        JPA["«component»<br/>Spring Data JPA<br/>*JpaRepository"]
        Entidades["«component»<br/>Entidades JPA<br/>*Entity"]
    end

    %% ===================== CONFIGURACIÓN =====================
    subgraph CFG["Configuración"]
        CargaInicial["«component»<br/>Carga de datos iniciales<br/>CommandLineRunner: tipos de sala,<br/>salas, películas, funciones, productos"]
        Jackson["«component»<br/>JacksonConfig"]
    end

    %% ===================== INFRAESTRUCTURA =====================
    Flyway["«component»<br/>Flyway<br/>db/migration V1–V5"]
    DB[("PostgreSQL<br/>cineandes")]

    %% ===================== RELACIONES: WEB =====================
    Navegador -->|HTTP| CtrlMVC
    ClienteAPI -->|HTTP · JSON| CtrlREST
    CtrlMVC -->|renderiza| Vistas
    CtrlREST --> DTOs

    CtrlMVC --> SERV
    CtrlMVC --> Confiteria
    CtrlMVC -.->|"acceso directo: UsuarioRepositorio,<br/>PeliculaRepositorio, SalaRepositorio"| Puertos

    CtrlREST --> SERV

    %% ===================== RELACIONES: SERVICIOS =====================
    SERV --> Puertos
    SCompra --> Builder
    SCompra --> Tarifas
    SCompra --> Validaciones

    %% ===================== RELACIONES: DOMINIO =====================
    Validaciones --> Puertos
    Builder --> Modelo
    Confiteria --> Modelo

    %% ===================== RELACIONES: PERSISTENCIA =====================
    Adaptadores -.->|implementa| Puertos
    Adaptadores --> JPA
    JPA --> Entidades
    JPA -->|JDBC| DB
    Flyway -->|migraciones| DB

    %% ===================== RELACIONES: CONFIGURACIÓN =====================
    CargaInicial --> Puertos
    CargaInicial --> Fabricas

    %% ===================== ESTILOS =====================
    classDef comp fill:#e8f1ff,stroke:#3b6fb6,color:#111,stroke-width:1px
    classDef puerto fill:#fff4d6,stroke:#c28a00,color:#111,stroke-width:1px
    classDef externo fill:#eeeeee,stroke:#666666,color:#111,stroke-width:1px
    classDef bd fill:#e3f6e8,stroke:#2e8b57,color:#111,stroke-width:1px

    class CtrlMVC,CtrlREST,Vistas,DTOs,SUsuario,SFuncion,SCompra,SProducto,Modelo,Builder,Tarifas,Validaciones,Confiteria,Fabricas,Adaptadores,JPA,Entidades,CargaInicial,Jackson,Flyway comp
    class Puertos puerto
    class Navegador,ClienteAPI externo
    class DB bd

    style WEB fill:#f7f9fc,stroke:#3b6fb6,color:#111
    style SERV fill:#f7f9fc,stroke:#3b6fb6,color:#111
    style DOM fill:#fffdf5,stroke:#c28a00,color:#111
    style PERS fill:#f4fbf6,stroke:#2e8b57,color:#111
    style CFG fill:#f5f5f5,stroke:#888888,color:#111

```
## Diagrama de base de datos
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
        NUMERIC recargo_porcentaje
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