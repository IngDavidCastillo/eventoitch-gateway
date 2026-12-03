# eventoitch-gateway

API Gateway de EventoITCH con **Spring Cloud Gateway** (Spring Boot 4.1.1, Spring Cloud 2025.1.3, Java 21).

Es la **puerta única** del sistema: el cliente llama a `https://<gateway>/api/v1/...` y el Gateway reenvía la
petición al microservicio que le toca. A cada servicio lo busca **por nombre en Eureka** (`lb://ms-agenda`), así que
no necesita saber su dirección; si hay varias instancias, reparte la carga.

```
Cliente ──► Gateway (:8080) ──► Eureka: ¿dónde está ms-agenda? ──► ms-agenda
```

## Rutas

| Ruta | Microservicio (nombre en Eureka) | Variable para cambiarla |
|---|---|---|
| `/api/v1/usuarios/**` | ms-usuarios | `RUTA_USUARIOS` |
| `/api/v1/auth/**` | ms-autenticacion | `RUTA_AUTH` |
| `/api/v1/reservas/**` | ms-agenda | `RUTA_RESERVAS` |
| `/api/v1/eventos/**` | ms-eventos | `RUTA_EVENTOS` |
| `/api/v1/categorias/**` | ms-categorias | `RUTA_CATEGORIAS` |
| `/api/v1/espacios/**`, `/api/v1/tipos-espacio/**` | ms-espacios | `RUTA_ESPACIOS` |
| `/api/v1/inscripciones/**` | ms-inscripciones | `RUTA_INSCRIPCIONES` |
| `/api/v1/asistencias/**` | ms-asistencia | `RUTA_ASISTENCIAS` |
| `/api/v1/qr/**` | ms-qr | `RUTA_QR` |
| `/api/v1/notificaciones/**` | ms-notificaciones | `RUTA_NOTIFICACIONES` |
| `/api/v1/constancias/**` | ms-constancias | `RUTA_CONSTANCIAS` |
| `/api/v1/reportes/**` | ms-reportes | `RUTA_REPORTES` |
| `/api/v1/clima/**` | ms-clima | `RUTA_CLIMA` |

Si un servicio no está registrado en Eureka (o se registró con una dirección interna de su hosting), se le puede
poner su URL directa con la variable, por ejemplo `RUTA_QR=https://ms-qr-1d90.onrender.com`.

El Gateway **no valida el JWT**: el header `Authorization` pasa igual y cada microservicio valida el token como
siempre. También responde CORS para el frontend.

Rutas activas: `GET /actuator/gateway/routes` · Salud: `GET /actuator/health`

## Variables de entorno

| Variable | Qué va | Por defecto |
|---|---|---|
| `PORT` | Puerto | 8080 |
| `EUREKA_ENABLED` | Usar Eureka | true |
| `EUREKA_URL` | Servidor Eureka | http://localhost:8761/eureka |
| `EUREKA_HOSTNAME` | Nombre público con que se registra (en la nube) | el del equipo |
| `EUREKA_PREFER_IP` / `EUREKA_HTTP` / `EUREKA_HTTPS` | Cómo se anuncia en Eureka (en la nube: false / false / true) | true / true / false |
| `CORS_ORIGENES` | Orígenes del frontend | http://localhost:5173,https://eventoitch-front.vercel.app |
| `GATEWAY_CONEXION_MS` / `GATEWAY_RESPUESTA` | Tiempo máximo para conectar / responder | 15000 / 90s |
| `RUTA_...` | URL directa de un servicio (opcional) | lb://<servicio> |

## Ejecutar en local

1. Levantar Eureka (`eventoitch-eureka-server`, puerto 8761) y los microservicios con `EUREKA_ENABLED=true`.
2. `mvnw spring-boot:run` (o `mvnw package` y `java -jar target/eventoitch-gateway-0.0.1-SNAPSHOT.jar`).
3. Probar: `http://localhost:8080/actuator/gateway/routes` y, por ejemplo, `http://localhost:8080/api/v1/usuarios/1`.

## Desplegar en Render

1. New → Web Service → este repositorio, rama `main`, runtime **Docker**, plan Free.
2. Variables: `EUREKA_URL=https://eventoitch-eureka.onrender.com/eureka`, `EUREKA_HOSTNAME=<nombre>.onrender.com`,
   `EUREKA_PREFER_IP=false`, `EUREKA_HTTP=false`, `EUREKA_HTTPS=true`.
3. Al terminar, aparece como **EVENTOITCH-GATEWAY** en Eureka.
