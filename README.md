# 🚗 Sistema de Gestión - Centro de Lavado de Vehículos

API REST desarrollada con **Java 21 + Spring Boot 3.4.5 + PostgreSQL** para digitalizar la operación diaria de un centro de lavado de vehículos. Permite gestionar clientes, vehículos, órdenes de servicio, pagos y el ciclo de vida completo de una atención.

---

## 📋 Tabla de Contenidos

- [Descripción del Proyecto](#-descripción-del-proyecto)
- [Tecnologías Utilizadas](#-tecnologías-utilizadas)
- [Arquitectura del Proyecto](#-arquitectura-del-proyecto)
- [Diagrama de Clases](#-diagrama-de-clases)
- [Modelo de Datos](#-modelo-de-datos)
- [Configuración e Instalación](#-configuración-e-instalación)
- [Endpoints de la API](#-endpoints-de-la-api)
- [Pruebas con Postman](#-pruebas-con-postman)
- [Ciclo de Vida de una Orden](#-ciclo-de-vida-de-una-orden)
- [Decisiones de Diseño](#-decisiones-de-diseño)
- [Autores](#-autores)

---

## 📌 Descripción del Proyecto

Un centro de lavado de vehículos necesitaba digitalizar su operación diaria que hasta entonces manejaba de forma manual. Este sistema permite:

- Registrar **clientes** y sus **vehículos**
- Crear **órdenes de servicio** asociadas a un vehículo
- Agregar **uno o varios servicios** a cada orden (lavado básico, premium, polichado, etc.)
- Controlar el **estado** de cada atención a lo largo de su ciclo de vida
- Registrar los **pagos** realizados por cada orden
- Consultar el **detalle completo** de una orden con toda su información

El sistema está diseñado para crecer: nuevos tipos de servicios, promociones, recargos o formas de pago pueden incorporarse sin romper la estructura existente.

---

## 🛠 Tecnologías Utilizadas

| Tecnología | Versión | Uso |
|---|---|---|
| Java | 21 | Lenguaje principal |
| Spring Boot | 3.4.5 | Framework principal |
| Spring Data JPA | — | Persistencia y acceso a datos |
| Spring Web | — | Exposición de endpoints REST |
| Spring Validation | — | Validación de datos |
| PostgreSQL | 42.x | Base de datos relacional |
| Lombok | — | Reducción de código boilerplate |
| spring-dotenv | 3.0.0 | Manejo de variables de entorno (.env) |
| Hibernate | — | ORM (Object Relational Mapping) |
| Maven | — | Gestión de dependencias |
| IntelliJ IDEA | — | IDE de desarrollo |
| Postman | — | Pruebas de la API |
| PlantUML | — | Diagrama de clases |

---

## 🏗 Arquitectura del Proyecto

El proyecto sigue una arquitectura en capas estándar de Spring Boot:

```
src/main/java/com/lavado/vehiculos/
│
├── model/                  ← Entidades JPA (tablas de la BD)
│   ├── enums/              ← Enumeraciones del sistema
│   │   ├── EstadoOrden.java
│   │   ├── TipoVehiculo.java
│   │   └── MetodoPago.java
│   ├── Cliente.java
│   ├── Vehiculo.java
│   ├── Servicio.java
│   ├── Orden.java
│   ├── OrdenServicio.java
│   └── Pago.java
│
├── repository/             ← Interfaces JPA (acceso a BD)
│   ├── ClienteRepository.java
│   ├── VehiculoRepository.java
│   ├── OrdenRepository.java
│   ├── ServicioRepository.java
│   ├── OrdenServicioRepository.java
│   └── PagoRepository.java
│
├── service/                ← Lógica de negocio
│   ├── ClienteService.java
│   ├── VehiculoService.java
│   ├── OrdenService.java
│   ├── ServicioService.java
│   └── PagoService.java
│
├── controller/             ← Endpoints REST
│   ├── ClienteController.java
│   ├── VehiculoController.java
│   ├── OrdenController.java
│   ├── ServicioController.java
│   └── PagoController.java
│
└── dto/                    ← Objetos de transferencia de datos
    ├── OrdenDetalleDTO.java
    └── PagoRequestDTO.java
```

### ¿Qué hace cada capa?

- **Model**: Define las entidades que se mapean a tablas en PostgreSQL. Solo contiene atributos, getters, setters y constructores.
- **Repository**: Interfaces que extienden `JpaRepository`. Spring genera automáticamente las consultas SQL en tiempo de ejecución.
- **Service**: Contiene toda la lógica del negocio: validaciones, reglas (no pagar una orden no finalizada, no procesar una orden sin servicios, etc.).
- **Controller**: Recibe las peticiones HTTP, llama al service correspondiente y devuelve la respuesta.
- **DTO**: Clases especiales para transferir datos específicos sin exponer el modelo completo (por ejemplo, el detalle de una orden).

---

## 📊 Diagrama de Clases

El siguiente diagrama muestra la arquitectura completa del sistema con todas sus capas, relaciones, atributos y métodos:

![Diagrama de Clases](images/DiagramaClases_LavadoVehiculos.png)

> Diagrama generado con PlantUML. Incluye las capas: model, repository, service, controller y dto.

---

## 🗄 Modelo de Datos

### Entidades principales

| Entidad | Tabla BD | Descripción |
|---|---|---|
| `Cliente` | `clientes` | Persona que trae el vehículo |
| `Vehiculo` | `vehiculos` | Vehículo asociado a un cliente |
| `Servicio` | `servicios` | Tipo de servicio ofrecido (lavado, polichado, etc.) |
| `Orden` | `ordenes` | Orden de atención creada para un vehículo |
| `OrdenServicio` | `orden_servicios` | Tabla intermedia que relaciona Orden con Servicio |
| `Pago` | `pagos` | Registro del pago de una orden |

### Enumeraciones

**`EstadoOrden`** — Ciclo de vida de una orden:
```
REGISTRADA → EN_PROCESO → FINALIZADA → ENTREGADA
                                  ↘ CANCELADA
```

**`TipoVehiculo`**:
```
MOTO | AUTOMOVIL | CAMIONETA | BUS | CAMION
```

**`MetodoPago`**:
```
EFECTIVO | TARJETA_CREDITO | TARJETA_DEBITO | TRANSFERENCIA | NEQUI | DAVIPLATA
```

### Relaciones entre entidades

```
Cliente  ──< Vehiculo ──< Orden ──< OrdenServicio >── Servicio
                                └── Pago
```

- Un **Cliente** puede tener muchos **Vehículos**
- Un **Vehículo** puede tener muchas **Órdenes** a lo largo del tiempo
- Una **Orden** puede tener uno o varios **Servicios** (a través de OrdenServicio)
- Una **Orden** tiene máximo un **Pago**

---

## ⚙ Configuración e Instalación

### Requisitos previos

- Java 21
- Maven
- PostgreSQL instalado y corriendo
- IntelliJ IDEA (recomendado)

### 1. Clonar el repositorio

```bash
git clone https://github.com/dramirezdlp99/proyecto-integrador-poo.git
cd proyecto-integrador-poo
```

### 2. Crear la base de datos en PostgreSQL

```sql
CREATE DATABASE lavado_vehiculos;
```

### 3. Crear el archivo `.env` en la raíz del proyecto

```env
DB_URL=jdbc:postgresql://localhost:5432/lavado_vehiculos
DB_USERNAME=postgres
DB_PASSWORD=tu_contraseña_aqui
```

> ⚠️ Este archivo está en `.gitignore` y **nunca se sube al repositorio** para proteger las credenciales.

### 4. `application.properties`

```properties
spring.datasource.url=${DB_URL}
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}
spring.datasource.driver-class-name=org.postgresql.Driver

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect
spring.jpa.properties.hibernate.format_sql=true

server.port=9096
```

### 5. Ejecutar el proyecto

```bash
.\mvnw spring-boot:run
```

Al iniciar, Hibernate crea automáticamente todas las tablas en la base de datos. La API queda disponible en:

```
http://localhost:9096
```

---

## 🌐 Endpoints de la API

### 📌 ¿Qué es GET, POST, PATCH y DELETE?

Antes de ver los endpoints, es importante entender los **métodos HTTP** que usa la API:

| Método | ¿Para qué sirve? | Analogía |
|---|---|---|
| **GET** | Consultar/obtener información | "Muéstrame esto" |
| **POST** | Crear algo nuevo | "Registra esto" |
| **PUT** | Actualizar todo un registro | "Reemplaza todo esto" |
| **PATCH** | Actualizar solo una parte | "Solo cambia este campo" |
| **DELETE** | Eliminar un registro | "Borra esto" |

> 💡 **PATCH** se usa específicamente para cambiar el **estado de una orden** porque no queremos reemplazar toda la orden, solo modificar ese campo. Es más eficiente y semánticamente correcto que PUT para actualizaciones parciales.

---

### 👤 Clientes — `/api/clientes`

| Método | Endpoint | Descripción |
|---|---|---|
| GET | `/api/clientes` | Listar todos los clientes |
| GET | `/api/clientes/{id}` | Buscar cliente por ID |
| POST | `/api/clientes` | Crear nuevo cliente |
| PUT | `/api/clientes/{id}` | Actualizar cliente |
| DELETE | `/api/clientes/{id}` | Eliminar cliente |

**Body para crear/actualizar cliente:**
```json
{
  "nombre": "David",
  "apellido": "Ramirez",
  "cedula": "1234567159",
  "telefono": "3001234567",
  "email": "david@email.com"
}
```

---

### 🚗 Vehículos — `/api/vehiculos`

| Método | Endpoint | Descripción |
|---|---|---|
| GET | `/api/vehiculos` | Listar todos los vehículos |
| GET | `/api/vehiculos/{id}` | Buscar vehículo por ID |
| GET | `/api/vehiculos/placa/{placa}` | Buscar vehículo por placa |
| GET | `/api/vehiculos/cliente/{clienteId}` | Vehículos de un cliente |
| POST | `/api/vehiculos/cliente/{clienteId}` | Crear vehículo para un cliente |
| DELETE | `/api/vehiculos/{id}` | Eliminar vehículo |

**Body para crear vehículo:**
```json
{
  "placa": "QPO223",
  "marca": "Toyota",
  "modelo": "Corolla",
  "color": "Blanco",
  "tipoVehiculo": "AUTOMOVIL"
}
```

**Valores válidos para `tipoVehiculo`:** `MOTO`, `AUTOMOVIL`, `CAMIONETA`, `BUS`, `CAMION`

---

### 🧴 Servicios — `/api/servicios`

| Método | Endpoint | Descripción |
|---|---|---|
| GET | `/api/servicios` | Listar todos los servicios |
| GET | `/api/servicios/activos` | Listar solo servicios activos |
| GET | `/api/servicios/{id}` | Buscar servicio por ID |
| POST | `/api/servicios` | Crear nuevo servicio |
| PUT | `/api/servicios/{id}` | Actualizar servicio |
| DELETE | `/api/servicios/{id}` | Eliminar servicio |

**Body para crear servicio:**
```json
{
  "nombre": "Lavado Básico",
  "descripcion": "Lavado exterior con agua y jabón",
  "precio": 15000,
  "activo": true
}
```

---

### 📋 Órdenes — `/api/ordenes`

| Método | Endpoint | Descripción |
|---|---|---|
| GET | `/api/ordenes` | Listar todas las órdenes |
| GET | `/api/ordenes/{id}` | Buscar orden por ID |
| GET | `/api/ordenes/{id}/detalle` | Detalle completo de una orden |
| GET | `/api/ordenes/estado/{estado}` | Filtrar órdenes por estado |
| POST | `/api/ordenes/vehiculo/{vehiculoId}` | Crear nueva orden |
| POST | `/api/ordenes/{ordenId}/servicios/{servicioId}` | Agregar servicio a orden |
| PATCH | `/api/ordenes/{id}/estado` | Cambiar estado de la orden |

**Body para crear orden:**
```json
{
  "observaciones": "Vehículo muy sucio, prestar atención al interior"
}
```

**Body para agregar servicio a orden:**
```json
{
  "observacion": "Aplicar cera después del lavado"
}
```

**Body para cambiar estado (PATCH):**
```json
{
  "estado": "EN_PROCESO"
}
```

**Valores válidos para `estado`:** `REGISTRADA`, `EN_PROCESO`, `FINALIZADA`, `ENTREGADA`, `CANCELADA`

---

### 💳 Pagos — `/api/pagos`

| Método | Endpoint | Descripción |
|---|---|---|
| GET | `/api/pagos` | Listar todos los pagos |
| GET | `/api/pagos/orden/{ordenId}` | Buscar pago de una orden |
| POST | `/api/pagos` | Registrar pago de una orden |

**Body para registrar pago:**
```json
{
  "ordenId": 1,
  "monto": 50000,
  "metodoPago": "EFECTIVO",
  "referencia": "PAGO-001"
}
```

**Valores válidos para `metodoPago`:** `EFECTIVO`, `TARJETA_CREDITO`, `TARJETA_DEBITO`, `TRANSFERENCIA`, `NEQUI`, `DAVIPLATA`

---

## 🧪 Pruebas con Postman

Se realizaron pruebas completas de todos los endpoints siguiendo el flujo real del negocio. A continuación se muestran las capturas del flujo de prueba exitoso.

> **Base URL:** `http://localhost:9096`
> **Header requerido:** `Content-Type: application/json`

---

### 1. Crear Servicio 1 — Lavado Básico

`POST /api/servicios`

![Crear Servicio 1](images/crearServicio1.png)

**Response `200 OK`:**
```json
{
  "id": 3,
  "nombre": "Lavado Básico",
  "descripcion": "Lavado exterior con agua y jabón",
  "precio": 15000,
  "activo": true
}
```

---

### 2. Crear Servicio 2 — Lavado Premium

`POST /api/servicios`

![Crear Servicio 2](images/crearServicio2.png)

**Response `200 OK`:**
```json
{
  "id": 4,
  "nombre": "Lavado Premium",
  "descripcion": "Lavado exterior e interior completo",
  "precio": 35000,
  "activo": true
}
```

---

### 3. Crear Cliente

`POST /api/clientes`

![Crear Cliente](images/crearCliente.png)

**Response `200 OK`:**
```json
{
  "id": 2,
  "nombre": "David",
  "apellido": "Ramirez",
  "cedula": "1234567159",
  "telefono": "3001234567",
  "email": "david@email.com"
}
```

---

### 4. Crear Vehículo

`POST /api/vehiculos/cliente/1`

![Crear Vehículo](images/crearVehiculo.png)

**Response `200 OK`:**
```json
{
  "id": 3,
  "placa": "QPO223",
  "marca": "Toyota",
  "modelo": "Corolla",
  "color": "Blanco",
  "tipoVehiculo": "AUTOMOVIL",
  "cliente": { ... }
}
```

---

### 5. Crear Orden

`POST /api/ordenes/vehiculo/1`

![Crear Orden](images/crearOrden.png)

**Response `200 OK`:**
```json
{
  "id": 2,
  "fechaCreacion": "2026-04-23T18:17:34.7491919",
  "fechaFinalizacion": null,
  "estado": "REGISTRADA",
  "observaciones": "Vehículo muy sucio, prestar atención al interior",
  "total": 0,
  "vehiculo": { ... }
}
```

> La orden inicia automáticamente en estado `REGISTRADA` con total `0`.

---

### 6. Cambiar Estado a EN_PROCESO

`PATCH /api/ordenes/1/estado`

![Cambiar estado EN_PROCESO](images/cambiarEstadoEnProceso.png)

**Body:**
```json
{ "estado": "EN_PROCESO" }
```

**Response `200 OK`:**
```json
{
  "id": 1,
  "estado": "EN_PROCESO",
  "total": 50000,
  ...
}
```

> ⚠️ **Regla de negocio:** No se puede cambiar a `EN_PROCESO` si la orden no tiene servicios agregados.

---

### 7. Cambiar Estado a FINALIZADA

`PATCH /api/ordenes/1/estado`

![Cambiar estado FINALIZADA](images/cambiarEstadoFinalizada.png)

**Body:**
```json
{ "estado": "FINALIZADA" }
```

**Response `200 OK`:**
```json
{
  "id": 1,
  "estado": "FINALIZADA",
  "fechaFinalizacion": "2026-04-23T18:18:45.6271956",
  "total": 50000,
  ...
}
```

> Al finalizar, se registra automáticamente la `fechaFinalizacion`.

---

### 8. Ver Detalle Completo de la Orden

`GET /api/ordenes/1/detalle`

![Ver Detalle completo](images/verDetalle.png)

**Response `200 OK`:**
```json
{
  "ordenId": 1,
  "estado": "FINALIZADA",
  "fechaCreacion": "2026-04-23T17:57:23.30092",
  "placaVehiculo": "ABC123",
  "nombreCliente": "Daniers Solarte",
  "servicios": [
    "Lavado Básico - $15000.00",
    "Lavado Premium - $35000.00"
  ],
  "total": 50000.00,
  "pagada": false
}
```

---

## 🔄 Ciclo de Vida de una Orden

Una orden pasa por los siguientes estados en su ciclo de vida normal:

```
   [Crear Orden]
        ↓
  REGISTRADA  ──→  CANCELADA
        ↓
  EN_PROCESO  ──→  CANCELADA
        ↓
  FINALIZADA
        ↓
  [Registrar Pago]
        ↓
   ENTREGADA
```

### Reglas de negocio implementadas

| Regla | Descripción |
|---|---|
| No orden vacía | No se puede cambiar a `EN_PROCESO` sin servicios |
| No doble pago | No se puede registrar un pago si la orden ya fue pagada |
| Solo pagar finalizadas | Solo se pueden pagar órdenes en estado `FINALIZADA` |
| Monto válido | El monto del pago no puede ser menor al total de la orden |
| No agregar a cerradas | No se pueden agregar servicios a órdenes finalizadas, entregadas o canceladas |
| Placa única | No se puede registrar dos vehículos con la misma placa |
| Cédula única | No se puede registrar dos clientes con la misma cédula |
| Auto-entrega | Al registrar el pago, la orden pasa automáticamente a `ENTREGADA` |
| Total automático | El total de la orden se recalcula automáticamente al agregar servicios |

---

## 🧠 Decisiones de Diseño

### ¿Por qué PATCH para cambiar el estado?

`PATCH` se usa cuando queremos modificar **solo una parte** de un recurso, no reemplazarlo completo. En este caso, al cambiar el estado de una orden no queremos tocar los servicios, el vehículo ni ningún otro campo — solo el estado. Si usáramos `PUT`, tendríamos que enviar todos los campos de la orden, lo que sería innecesario e ineficiente.

### ¿Por qué una tabla `OrdenServicio` en lugar de una relación directa?

Porque necesitamos guardar el **precio que se cobró en el momento** de la atención (`precioAplicado`). Si el precio de un servicio cambia en el futuro, las órdenes históricas deben mantener el precio original. Esta tabla actúa como tabla intermedia enriquecida.

### ¿Por qué usar `@JsonIgnore`?

Las entidades tienen relaciones bidireccionales (Cliente → Vehiculo → Orden → ...). Sin `@JsonIgnore`, Jackson entraría en un bucle infinito al serializar a JSON. Se aplica en las colecciones del lado "uno" para cortar el ciclo.

### ¿Por qué DTOs?

El `OrdenDetalleDTO` permite devolver una vista consolidada de la orden sin exponer la estructura interna de la base de datos. También evita problemas de serialización y permite incluir campos calculados como `pagada`.

### ¿Por qué `.env` + `spring-dotenv`?

Las credenciales de la base de datos son sensibles y nunca deben subirse al repositorio. Con `.env` + `.gitignore` cada desarrollador tiene sus propias credenciales locales sin afectar a los demás.

### Persistencia con `spring.jpa.hibernate.ddl-auto=update`

Hibernate crea y actualiza las tablas automáticamente al iniciar la aplicación. Esto cumple el requerimiento de persistencia del proyecto: los datos sobreviven entre reinicios del servidor porque se almacenan en PostgreSQL.

---

## 📁 Estructura de archivos entregados

```
proyecto-integrador-poo/
├── src/                          ← Código fuente completo
├── images/
│   ├── DiagramaClases_LavadoVehiculos.png  ← Diagrama PlantUML
│   ├── crearServicio1.png
│   ├── crearServicio2.png
│   ├── crearCliente.png
│   ├── crearVehiculo.png
│   ├── crearOrden.png
│   ├── cambiarEstadoEnProceso.png
│   ├── cambiarEstadoFinalizada.png
│   └── verDetalle.png
├── diagrama.puml                 ← Código fuente del diagrama
├── .env                          ← Variables de entorno (NO se sube)
├── .gitignore                    ← Archivos excluidos del repo
├── pom.xml                       ← Dependencias Maven
└── README.md                     ← Este archivo
```

---

## 👥 Autores

Trabajo realizado por:

**David Fernando Ramírez de la Parra**
**Daniers Alexander Solarte Limas**

Proyecto Integrador — Programación Orientada a Objetos
2026