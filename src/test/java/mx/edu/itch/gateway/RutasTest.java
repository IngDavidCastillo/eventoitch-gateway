package mx.edu.itch.gateway;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.gateway.route.Route;
import org.springframework.cloud.gateway.route.RouteLocator;

/** Arranca el Gateway sin Eureka y revisa que esten las rutas de todos los microservicios. */
@SpringBootTest(properties = "eureka.client.enabled=false")
class RutasTest {

    @Autowired
    private RouteLocator rutas;

    @Test
    void estanTodasLasRutas() {
        List<Route> lista = rutas.getRoutes().collectList().block();
        assertThat(lista).extracting(Route::getId).containsExactly("usuarios", "auth", "reservas", "eventos",
                "categorias", "espacios", "inscripciones", "asistencias", "qr", "notificaciones", "constancias",
                "reportes", "clima");
        assertThat(lista).filteredOn(r -> r.getId().equals("reservas")).first()
                .satisfies(r -> assertThat(r.getUri().toString()).isEqualTo("lb://ms-agenda"));
    }
}
