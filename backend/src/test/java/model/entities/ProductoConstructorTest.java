package model.entities;

import es.udc.paproject.backend.model.entities.Categoria;
import es.udc.paproject.backend.model.entities.Producto;
import es.udc.paproject.backend.model.entities.Puja;
import es.udc.paproject.backend.model.entities.User;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class ProductoConstructorTest {

    private static final Long ID = 1L;
    private static final String NOMBRE = "Producto";
    private static final String DESCRIPCION = "Descripcion";
    private static final LocalDateTime FECHA_PUBLICACION = LocalDateTime.of(2026, 1, 1, 10, 0);
    private static final LocalDateTime FECHA_FIN_PUJA = FECHA_PUBLICACION.plusDays(1);
    private static final Double PRECIO_SALIDA = 10.0;
    private static final Double VALOR_ACTUAL = 12.0;
    private static final String INFORMACION_ENVIO = "Envio";
    private static final Categoria CATEGORIA = new Categoria("Categoria");
    private static final User PUBLICADOR =
            new User("usuario", "password", "Nombre", "Apellido", "usuario@example.com");
    private static final Long VERSION = 2L;
    private static final Puja PUJA_GANADORA = new Puja();

    private Producto createProducto() {
        return new Producto(ID, NOMBRE, DESCRIPCION, FECHA_PUBLICACION, FECHA_FIN_PUJA,
                PRECIO_SALIDA, VALOR_ACTUAL, INFORMACION_ENVIO, CATEGORIA, PUBLICADOR,
                VERSION, PUJA_GANADORA);
    }

    @Test
    void constructorSetsId() {
        assertEquals(ID, createProducto().getId());
    }

    @Test
    void constructorSetsNombre() {
        assertEquals(NOMBRE, createProducto().getNombre());
    }

    @Test
    void constructorSetsDescripcion() {
        assertEquals(DESCRIPCION, createProducto().getDescripcion());
    }

    @Test
    void constructorSetsFechaPublicacion() {
        assertEquals(FECHA_PUBLICACION, createProducto().getFechaPublicacion());
    }

    @Test
    void constructorSetsFechaFinPuja() {
        assertEquals(FECHA_FIN_PUJA, createProducto().getFechaFinPuja());
    }

    @Test
    void constructorSetsPrecioSalida() {
        assertEquals(PRECIO_SALIDA, createProducto().getPrecioSalida());
    }

    @Test
    void constructorSetsValorActual() {
        assertEquals(VALOR_ACTUAL, createProducto().getValorActual());
    }

    @Test
    void constructorSetsInformacionEnvio() {
        assertEquals(INFORMACION_ENVIO, createProducto().getInformacionEnvio());
    }

    @Test
    void constructorSetsCategoria() {
        assertSame(CATEGORIA, createProducto().getCategoria());
    }

    @Test
    void constructorSetsPublicador() {
        assertSame(PUBLICADOR, createProducto().getPublicador());
    }

    @Test
    void constructorSetsVersion() {
        assertEquals(VERSION, createProducto().getVersion());
    }

    @Test
    void constructorSetsPujaGanadora() {
        assertSame(PUJA_GANADORA, createProducto().getPujaGanadora());
    }
}
