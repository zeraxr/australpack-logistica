# AustralPack Logística — Gestión de Encomiendas y Despacho Regional

## Stack Tecnológico
- **Lenguaje:** Java 21
- **Interfaz gráfica:** JavaFX 21.0.6
- **Gestión de compilación:** Maven Wrapper (`mvnw` / `mvnw.cmd`)
- **Base de datos:** MariaDB 10.11.19 (XAMPP)
- **Driver JDBC:** MySQL Connector/J 8.0.33

## Arquitectura de Capas
- **Modelo y Excepciones (`model/`, `exception/`):** Jerarquía OOP con herencia polimórfica (`Envio`, `PaqueteEstandar`, `CargaRefrigerada`, `CargaPaletizada`), interfaz `Despachable`, enum `EstadoEnvio`, entidad `Remitente` y excepciones específicas (`ValidacionEnvioException`, `PersistenciaException`).
- **Persistencia (`conexion/`, `dao/`):** Conexión centralizada en `ConexionBD` y patrón DAO JDBC con `PreparedStatement` y manejo transaccional explícito (`RemitenteDAOJdbc`, `EnvioDAOJdbc`).
- **Repositorio (`repository/`):** Desacoplamiento mediante inyección por constructor de interfaces DAO (`RemitenteRepository`, `EnvioRepository`) y filtrado en memoria.
- **Presentación (`controller/`, `view/`, `css/`):** Patrón MVC en JavaFX con vista principal tabular, formulario modal para creación/edición y hoja de estilos CSS propia.
- **Base de datos (3FN):** Esquema relacional `australpack` normalizado en 7 tablas con herencia tabla por subtipo (`remitente`, `tipo_envio`, `estado_envio`, `envio`, `paquete_estandar`, `carga_refrigerada`, `carga_paletizada`).

## Creación de la Base de Datos
1. Iniciar el servicio **MySQL** desde el Panel de Control de XAMPP.
2. Ejecutar el script `scripts/australpack_mysql.sql` desde MySQL Workbench o por consola:

```powershell
cmd /c "C:\xampp\mysql\bin\mysql.exe --default-character-set=utf8mb4 -u root < scripts\australpack_mysql.sql"
```

## Ejecución de la Aplicación
Desde la raíz de `australpack-logistica/`, ejecutar:

```powershell
.\mvnw.cmd javafx:run
```
