# PETSALUD — Semana 6

Backend de Clínica Veterinaria PETSALUD para la actividad de integración y aplicación de pruebas unitarias con JUnit.

## Requisitos

- JDK 17 o superior.
- Maven Wrapper incluido en el proyecto.
- MySQL solo para ejecutar la aplicación con la configuración de `src/main/resources/application.properties`.

Las pruebas usan `src/test/resources/application.properties`, que excluye la autoconfiguración de JDBC/JPA y no requiere una base MySQL.

## Configuración de seguridad

La API usa HTTP Basic sin estado. Las contraseñas registradas se codifican con BCrypt mediante el `PasswordEncoder` de Spring Security.

| Recurso | Acceso configurado |
|---|---|
| `POST /api/usuarios/registro` | Público |
| Consultas `GET /api/productos/**` | CLIENTE, VETERINARIO o ADMIN |
| Cambios en `/api/productos/**` | ADMIN |
| `/api/expedientes/**` | VETERINARIO o ADMIN |
| Agendar cita | CLIENTE o ADMIN |
| Agenda veterinaria, rangos de fecha y cambio/cancelación de citas | VETERINARIO o ADMIN |
| Otras consultas de citas | CLIENTE, VETERINARIO o ADMIN |
| Consultas de mascotas | CLIENTE, VETERINARIO o ADMIN |
| Crear, actualizar o eliminar mascotas | CLIENTE o ADMIN |
| Crear ventas y consultar ventas por usuario | CLIENTE o ADMIN |
| Consultar todas las ventas | ADMIN |
| Consultas de notificaciones y recompensas | CLIENTE o ADMIN |
| Crear notificaciones | VETERINARIO o ADMIN |
| Cambios en notificaciones | CLIENTE o ADMIN |
| Crear o eliminar recompensas y gestionar usuarios | ADMIN |

Las operaciones que cambian datos requieren token CSRF además de autenticación.
El modelo de citas no define duración de atención, por lo que la disponibilidad se comprueba para el mismo veterinario y la misma fecha/hora exacta, considerando citas en estado `Agendada`.

## Ejecutar las pruebas

Desde esta carpeta:

```bash
./mvnw -B test
```

El comando compila el código y ejecuta JUnit mediante Surefire. JaCoCo genera automáticamente:

- Resultados de prueba en `target/surefire-reports/`.
- Reporte de cobertura HTML en `target/site/jacoco/index.html`.
- Reporte XML en `target/site/jacoco/jacoco.xml`.
- Reporte CSV en `target/site/jacoco/jacoco.csv`.

Para obtener cifras actualizadas después de cambios, ejecutar el comando anterior y usar los reportes recién generados. No se fija un umbral porcentual de cobertura porque la pauta oficial no especifica uno.

## Resultado de la última ejecución registrada

- Comando: `./mvnw -B test`.
- Compilación: correcta.
- Pruebas ejecutadas: 63.
- Aprobadas / fallidas / errores / omitidas: 63 / 0 / 0 / 0.
- Cobertura de líneas JaCoCo: 335/337 (**99,41%**).
- Cobertura de instrucciones: 1652/1657 (**99,70%**).
- Cobertura de métodos: 139/140 (**99,29%**).
- Cobertura de ramas: 32/36 (**88,89%**).
- Tiempo total del build: 10,779 s.
- Entorno de esta ejecución: JDK 21.0.7; compilación configurada con `release 17`.

Los dos renglones no cubiertos corresponden al arranque `main` de la aplicación. La cobertura de ramas no es total; revisar el XML/HTML para detalle por clase y método.

## Evidencias de entrega

Los reportes reales de esta ejecución están en `target/surefire-reports/` y `target/site/jacoco/`. Incorporar capturas de la consola y del reporte JaCoCo junto con el informe técnico de la actividad. No se incluyen capturas simuladas.
