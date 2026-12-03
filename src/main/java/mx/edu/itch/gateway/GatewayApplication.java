package mx.edu.itch.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * API Gateway de EventoITCH.
 * Es la puerta unica del sistema: recibe /api/v1/... y reenvia cada peticion al microservicio que le toca,
 * buscandolo por nombre en Eureka (lb://ms-usuarios, lb://ms-agenda, ...). Las rutas estan en application.properties.
 * No valida el JWT: el header Authorization pasa tal cual y cada microservicio valida su token como siempre.
 */
@SpringBootApplication
public class GatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(GatewayApplication.class, args);
    }
}
