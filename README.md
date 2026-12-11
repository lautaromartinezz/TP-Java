# TP-Java — Sistema de Gestión de Planta (Monsters, Inc.)

Aplicación web desarrollada en **Java 21 (Jakarta EE / Servlet API 6)** para la gestión operativa de la planta de sustos de **Monsters, Inc.** Permite administrar empleados (monstruos, operarios y administradores), niños, puertas, puestos físicos, la planificación diaria de asignaciones, el registro de energía recolectada y el ranking de rendimiento.

---

## Stack Tecnológico

| Tecnología / Librería | Artefacto / Versión | Uso en el proyecto |
| :--- | :--- | :--- |
| **Java** | Temurin JDK 21 (`release 21`) | Lenguaje principal y compilación |
| **Apache Tomcat** | `10.0+` (Servlet API `6.0.0`) | Servidor de aplicaciones y contenedor web (`.war`) |
| **Apache Maven** | `maven-war-plugin 3.4.0` | Gestión de dependencias y empaquetado |
| **JSTL** | `jakarta.servlet.jsp.jstl 3.0.1` | Renderizado dinámico en vistas JSP |
| **MySQL / Percona** | `mysql-connector-j 9.3.0` | Persistencia relacional vía JDBC |
| **JWT (`jjwt`)** | `io.jsonwebtoken 0.11.5` | Autenticación stateless mediante cookies `HttpOnly` |
| **BCrypt (`jbcrypt`)** | `org.mindrot:jbcrypt 0.4` | Hashing y verificación segura de contraseñas |

---

## Requisitos e Instalación

### 1. Base de Datos con Docker

Levantar el contenedor de Percona Server / MySQL en el puerto `3307`:

```bash
docker run --name javaDB \
  -v /c/Users/TuUsuario/docker-volumes/javaDB:/var/lib/mysql \
  -e MYSQL_ROOT_HOST='%' \
  -e MYSQL_ALLOW_EMPTY_PASSWORD="yes" \
  -e MYSQL_PASSWORD="tpjava" \
  -e MYSQL_USER="tpjava" \
  -e MYSQL_DATABASE='javaDB' \
  -p 3307:3306 \
  -d percona/percona-server
```

Luego, ejecutar los scripts de la carpeta `db/` en orden:
1. `db/init.sql` — Creación de esquema, tablas y restricciones.
2. `db/dump.sql` — Carga inicial de roles, usuarios, miedos y datos de prueba.

### 2. Configuración en Eclipse

1. **Importar el proyecto:** `File > Import > Existing Maven Projects` y seleccionar la carpeta raíz `TP-Java`.
2. **Actualizar dependencias:** Clic derecho sobre el proyecto > `Maven > Update Project`.
3. **Configurar Tomcat 10:** `Window > Preferences > Server > Runtime Environments > Add > Apache Tomcat v10.0`.
4. **Ejecutar:** Clic derecho sobre el proyecto > `Run As > Run on Server` y seleccionar Tomcat 10.

---

## Arquitectura y Estructura del Proyecto

El sistema sigue una **arquitectura en capas** empaquetada como `.war`:

```text
Vista (JSP) ──▶ AuthFilter (JWT / RBAC) ──▶ Servlet (HTTP) ──▶ Controller (Negocio) ──▶ Data (JDBC) ──▶ MySQL
```

### Estructura de Directorios

```text
TP-Java/
├── db/                          # Scripts SQL (init.sql, dump.sql)
├── src/main/java/
│   ├── entities/                # Entidades de dominio (Monster, Nino, Puerta, Puesto, Resultado, Rol, Usuario, Miedo)
│   ├── dto/                     # Objetos de transferencia (AsignacionMonstruoDTO, MonsterRankingDTO)
│   ├── data/                    # Capa de acceso a datos vía JDBC + DbConnector
│   ├── controller/              # Lógica de negocio y validaciones por entidad
│   ├── filter/                  # Filtro de autenticación y autorización por rol (AuthFilter)
│   ├── servlet/                 # Controladores HTTP (@WebServlet)
│   └── util/                    # Utilidades transversales (AppLogger, HtmlUtil, PasswordUtil, ServletUtil)
├── src/main/webapp/
│   ├── css/app.css              # Estilos de la aplicación
│   ├── index.jsp                # Punto de entrada (redirige a /dashboard)
│   ├── login.jsp                # Formulario de inicio de sesión
│   ├── asignacion/              # Planificación diaria de planta (planta.jsp)
│   ├── miedo/                   # ABM de catálogo de miedos (list.jsp, form.jsp)
│   ├── monster/                 # ABM de empleados, ranking (ranking.jsp) y asignaciones del monstruo
│   ├── nino/                    # ABM de niños y sus miedos (list.jsp, form.jsp)
│   ├── puerta/                  # ABM de puertas (list.jsp, form.jsp)
│   ├── puesto/                  # ABM de puestos (list.jsp, form.jsp)
│   ├── puerta-asignada/         # ABM de puertas asignadas (list.jsp, form.jsp)
│   ├── puesto-asignado/         # ABM de puestos asignados (list.jsp, form.jsp)
│   ├── resultado/               # ABM de resultados de energía (list.jsp, form.jsp)
│   └── WEB-INF/                 # Recursos protegidos
│       ├── dashboard-admin.jsp
│       ├── dashboard-operario.jsp
│       ├── dashboard-monstruo.jsp
│       └── includes/            # Fragmentos compartidos (header, footer)
└── pom.xml                      # Configuración Maven (dependencias y plugins)
```

### Responsabilidad por Capa

| Capa | Paquete / Ruta | Responsabilidad |
| :--- | :--- | :--- |
| **Vista** | `src/main/webapp/**/*.jsp` | Renderizado HTML de listados, formularios y dashboards por rol |
| **Filter** | `src/main/java/filter` | Validación de cookie JWT y control de acceso basado en roles (`RBAC`) |
| **Servlet** | `src/main/java/servlet` | Manejo de peticiones HTTP (`GET`, `POST`, `PUT`, `DELETE`), respuestas HTML/JSON y ruteo |
| **Controller** | `src/main/java/controller` | Lógica de negocio y reglas de validación |
| **Data** | `src/main/java/data` | Consultas SQL parametrizadas, agregaciones y borrado ordenado vía JDBC |
| **Entities / DTO** | `src/main/java/{entities,dto}` | Modelos de dominio y objetos de proyección para vistas y reportes |
| **Util** | `src/main/java/util` | Hashing BCrypt, escape XSS (`HtmlUtil`), parseo de requests y logging |

---

## Seguridad, Autenticación y Roles

1. **Login (`POST /Login`):** Valida el `legajo` numérico y la contraseña contra `DataUsuario`. Las contraseñas se verifican con `BCrypt` (`PasswordUtil`), migrando automáticamente contraseñas heredadas en texto plano al primer inicio de sesión.
2. **Sesión con JWT:** Tras autenticar, emite un token JWT firmado con HMAC-SHA (validez de **1 hora**) con los claims `idMonstruo` y `rol`, almacenado en una cookie `HttpOnly` llamada `jwt_token`.
3. **Autorización (`AuthFilter`):** Intercepta todas las rutas (`/*`), excluye recursos públicos (`/login.jsp`, `/Login`, `/Logout`, `/index.jsp`, `/css/`, `/js/`, `/img/`) y restringe cada módulo según el rol:

| Rol | Legajo | Rutas Habilitadas | Funcionalidades Principales |
| :--- | :--- | :--- | :--- |
| **`admin`** | `1xx` | Acceso total (`/*`) | ABM completo de todas las entidades, edición histórica de resultados, métricas de últimos 7 días, ocupación de planta y top 3 de asustadores. |
| **`operario`** | `5xx` | `/dashboard`, `/asignacion`, `/puesto-asignado*`, `/puerta-asignada*`, `/monster?ranking=true` | Planificación diaria de puestos y puertas en planta, consulta de ranking y supervisión de ocupación del día. |
| **`monstruo`** | `1xxx` | `/dashboard`, `/resultado*`, `/monster?ranking=true` | Consulta de puertas pendientes del día, historial de sustos, promedio propio vs. planta, ranking y carga rápida de energía (`0`–`1000`). |

---

## Modelo de Datos y Reglas de Negocio

### Diagrama Entidad-Relación

```mermaid
erDiagram
    ROL ||--o{ USUARIO : "define rango"
    MONSTER ||--|| USUARIO : "posee credenciales"
    MONSTER ||--o{ MONSTER_MIEDO : "domina"
    MIEDO ||--o{ MONSTER_MIEDO : "es dominado"
    MIEDO ||--o{ NINO_MIEDO : "es padecido"
    NINO ||--o{ NINO_MIEDO : "padece"
    PUERTA ||--o| NINO : "pertenece a (1:1)"
    MONSTER ||--o{ PUESTO_ASIGNADO : "trabaja en"
    PUESTO ||--o{ PUESTO_ASIGNADO : "se asigna"
    PUESTO_ASIGNADO ||--o{ PUERTA_ASIGNADA : "agrupa"
    PUERTA ||--o{ PUERTA_ASIGNADA : "se coloca en"
    PUERTA_ASIGNADA ||--o| RESULTADO : "genera"

    ROL {
        int id PK
        string nombre
        int legajo_desde
        int legajo_hasta
    }
    MONSTER {
        int id PK
        string nombre
        int legajo UK
    }
    USUARIO {
        int id PK
        string username UK
        string password
        int id_rol FK
        int id_monster FK
    }
    MIEDO {
        int id PK
        string nombre
    }
    PUERTA {
        int id PK
        string numero
    }
    NINO {
        int id PK
        string nombre
        date fecha_nacimiento
        int id_puerta FK,UK
    }
    PUESTO {
        int id PK
        string nombre
        string descripcion
        string ubicacion
    }
    PUESTO_ASIGNADO {
        int id PK
        date fecha
        int id_monster FK
        int id_puesto FK
    }
    PUERTA_ASIGNADA {
        int id PK
        int id_puesto_asignado FK
        int id_puerta FK
    }
    RESULTADO {
        int id PK
        datetime fecha
        int energia_generada
        int id_puerta_asignada FK,UK
    }
```

### DTOs Principales
* **`AsignacionMonstruoDTO`:** Proyecta asignaciones y resultados combinados (`idAsignacion`, `idPuerta`, `numeroPuerta`, `nombreNino`, `nombrePuesto`, `nombreMonstruo`, `compatible`, `energiaGenerada`, `estado`, `fecha`, `fechaAsignacion`) para los tableros operativos e historiales.
* **`MonsterRankingDTO`:** Agrupa estadísticas de rendimiento por asustador (`energiaTotal`, `cantidadSustos`, `promedioEnergia`) e incluye `getIniciales()` para avatares en la interfaz.

### Reglas de Negocio
1. **Unicidad niño–puerta (1:1):** Todo niño tiene fecha de nacimiento obligatoria y exactamente una puerta libre asignada. Una puerta puede estar libre, pero no puede eliminarse si tiene un niño asociado.
2. **Compatibilidad de miedos:** Un monstruo solo puede asignarse a una puerta si comparte **al menos un miedo** con el niño de esa puerta. En la carga masiva (`/asignacion`), las puertas incompatibles se omiten automáticamente.
3. **Unicidad diaria en planta:** Un monstruo no puede cubrir más de un puesto en el mismo día, ni repetirse una misma puerta dentro de un mismo puesto asignado.
4. **Edición restringida al día actual:** En `/asignacion`, fechas pasadas son de solo lectura; solo la fecha actual (`LocalDate.now()`) es editable. Si un puesto o puerta ya tiene resultados cargados, no se permite modificar su monstruo ni desvincular las puertas con energía registrada.
5. **Carga y validación de energía:** La energía debe estar entre **0 y 1000**. Desde el perfil `monstruo`, el sistema valida que la puerta le pertenezca y corresponda al día en curso.
6. **Legajos y claves automáticas:** Al crear un empleado, se autogenera el siguiente legajo disponible según el rango de su rol (`1xx`, `5xx`, `1xxx`) y se sugiere una contraseña aleatoria de 8 caracteres alfanuméricos.

---

## Rutas HTTP (Servlets)

| Ruta | Servlet | Métodos | Descripción |
| :--- | :--- | :--- | :--- |
| `/Login` | `LoginServlet` | `POST` | Autentica por legajo y contraseña, crea cookie `jwt_token` y redirige a `/dashboard`. |
| `/Logout` | `LogoutServlet` | `GET` | Expira la cookie `jwt_token` y redirige a `/login.jsp`. |
| `/dashboard` | `DashboardServlet` | `GET` | Renderiza métricas y accesos rápidos según el rol (`admin`, `operario`, `monstruo`). |
| `/asignacion` | `AsignacionServlet` | `GET`, `POST` | Grilla operativa por fecha (`?fecha=`, `?editar=true`) y guardado masivo (HTML o JSON vía AJAX). |
| `/monster` | `MonsterServlet` | `GET`, `POST`, `PUT`, `DELETE` | ABM de empleados y miedos. Con `?ranking=true` soporta ordenamiento (`sort`) y filtro por rango (`desde`, `hasta`). |
| `/miedo` | `MiedoServlet` | `GET`, `POST`, `PUT`, `DELETE` | ABM del catálogo de miedos (soporta `_method=PUT/DELETE`). |
| `/nino` | `NinoServlet` | `GET`, `POST`, `PUT`, `DELETE` | ABM de niños, asignación de puerta libre y selección de miedos. |
| `/puerta` | `PuertaServlet` | `GET`, `POST`, `PUT`, `DELETE` | ABM de puertas físicas de la planta. |
| `/puesto` | `PuestoServlet` | `GET`, `POST`, `PUT`, `DELETE` | ABM de puestos de susto. |
| `/puesto-asignado` | `PuestoAsignadoServlet` | `GET`, `POST`, `PUT`, `DELETE` | ABM individual de asignaciones monstruo $\rightarrow$ puesto por fecha. |
| `/puerta-asignada` | `PuertaAsignadaServlet` | `GET`, `POST`, `PUT`, `DELETE` | ABM individual de puertas vinculadas a un puesto asignado, validando compatibilidad. |
| `/resultado` | `ResultadoServlet` | `GET`, `POST`, `PUT`, `DELETE` | Para `monstruo`: listado de asignaciones y carga rápida (`action=insert`). Para `admin`: gestión completa de resultados. |
