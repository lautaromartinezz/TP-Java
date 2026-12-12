# TP-Java

## Proposal

### Integrantes

- 52802 - Francisco Marcelo Gil
- 53192 - Lautaro Martinez

### Descripcion

Sistema de gestion de la empresa Monsters Inc. - Se registran los monstruos que van a asustar a los niños, todos los dias se les asigna un puesto y diferentes puertas al puesto, cuando terminan de asustar al niño designado se carga el resultado de la energia generada.

#### Modelo Relacional

```mermaid
erDiagram
    ROL ||--o{ USUARIO : "define rango"
    MONSTER ||--|| USUARIO : "posee credenciales"
    MONSTER ||--o{ MONSTER_MIEDO : "domina"
    MIEDO ||--o{ MONSTER_MIEDO : "es dominado"
    NINO ||--o{ NINO_MIEDO : "padece"
    MIEDO ||--o{ NINO_MIEDO : "es padecido"
    PUERTA ||--o| NINO : "pertenece a"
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
    MONSTER_MIEDO {
        int id_monster PK
        int id_miedo PK
    }
    PUERTA {
        int id PK
        string numero
    }
    NINO {
        int id PK
        string nombre
        date fecha_nacimiento
        int id_puerta FK
    }
    NINO_MIEDO {
        int id_nino PK
        int id_miedo PK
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
        int id_puerta_asignada FK
    }
```

#### Regularidad

|Requerimiento|Detalle/Listado de casos incluidos|
|:-|-:|
|ABMC simple|Monstruo,Puerta, Puesto|
|ABMC dependiente| Niño|
|CU NO-ABMC|resultado|
|Listado simple|Lista de todos los monstruos x energia generada|


#### Aprobación Directa

|Requerimiento|Detalle/Listado de casos incluidos|
|:-|-:|
|ABMC|Monstruo, Puerta, Puesto, Resultado|
|CU "Complejo"(nivel resumen)|ranking de monstruos de energía generada |
|Listado complejo|Lista de resultados por fecha|
|Nivel de acceso|Administrador, Asustador y Operario|

###### Requerimientos extra - AD
|Requerimiento |Detalle/Listado de casos incluidos|
|:-|:-|
|Manejo de archivos||
|Custom exceptions||
|Log de errores||
|Envio de emails||

---

