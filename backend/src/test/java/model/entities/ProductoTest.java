package model.entities;

import es.udc.paproject.backend.model.entities.Categoria;
import es.udc.paproject.backend.model.entities.Producto;
import es.udc.paproject.backend.model.entities.Puja;
import es.udc.paproject.backend.model.entities.User;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class ProductoTest {

    @Test
    void setIdAndGetId() {
        Producto producto = new Producto();
        producto.setId(1L);
        assertEquals(1L, producto.getId());
    }

    @Test
    void setNullIdAndGetId() {
        Producto producto = new Producto();
        producto.setId(null);
        assertNull(producto.getId());
    }

    @Test
    void setNombreAndGetNombre() {
        Producto producto = new Producto();
        producto.setNombre("Producto");
        assertEquals("Producto", producto.getNombre());
    }

    @Test
    void setNullNombreAndGetNombre() {
        Producto producto = new Producto();
        producto.setNombre(null);
        assertNull(producto.getNombre());
    }

    @Test
    void setDescripcionAndGetDescripcion() {
        Producto producto = new Producto();
        producto.setDescripcion("Descripción");
        assertEquals("Descripción", producto.getDescripcion());
    }

    @Test
    void setNullDescripcionAndGetDescripcion() {
        Producto producto = new Producto();
        producto.setDescripcion(null);
        assertNull(producto.getDescripcion());
    }

    @Test
    void setFechaPublicacionAndGetFechaPublicacion() {
        Producto producto = new Producto();
        LocalDateTime fecha = LocalDateTime.of(2026, 1, 1, 10, 0);
        producto.setFechaPublicacion(fecha);
        assertEquals(fecha, producto.getFechaPublicacion());
    }

    @Test
    void setNullFechaPublicacionAndGetFechaPublicacion() {
        Producto producto = new Producto();
        producto.setFechaPublicacion(null);
        assertNull(producto.getFechaPublicacion());
    }

    @Test
    void setFechaFinPujaAndGetFechaFinPuja() {
        Producto producto = new Producto();
        LocalDateTime fecha = LocalDateTime.of(2026, 1, 2, 10, 0);
        producto.setFechaFinPuja(fecha);
        assertEquals(fecha, producto.getFechaFinPuja());
    }

    @Test
    void setNullFechaFinPujaAndGetFechaFinPuja() {
        Producto producto = new Producto();
        producto.setFechaFinPuja(null);
        assertNull(producto.getFechaFinPuja());
    }

    @Test
    void setPrecioSalidaAndGetPrecioSalida() {
        Producto producto = new Producto();
        producto.setPrecioSalida(10.5);
        assertEquals(10.5, producto.getPrecioSalida());
    }

    @Test
    void setNullPrecioSalidaAndGetPrecioSalida() {
        Producto producto = new Producto();
        producto.setPrecioSalida(null);
        assertNull(producto.getPrecioSalida());
    }

    @Test
    void setValorActualAndGetValorActual() {
        Producto producto = new Producto();
        producto.setValorActual(12.5);
        assertEquals(12.5, producto.getValorActual());
    }

    @Test
    void setNullValorActualAndGetValorActual() {
        Producto producto = new Producto();
        producto.setValorActual(null);
        assertNull(producto.getValorActual());
    }

    @Test
    void setInformacionEnvioAndGetInformacionEnvio() {
        Producto producto = new Producto();
        producto.setInformacionEnvio("Envío incluido");
        assertEquals("Envío incluido", producto.getInformacionEnvio());
    }

    @Test
    void setNullInformacionEnvioAndGetInformacionEnvio() {
        Producto producto = new Producto();
        producto.setInformacionEnvio(null);
        assertNull(producto.getInformacionEnvio());
    }

    @Test
    void setCategoriaAndGetCategoria() {
        Producto producto = new Producto();
        Categoria categoria = new Categoria("Categoría");
        producto.setCategoria(categoria);
        assertEquals(categoria, producto.getCategoria());
    }

    @Test
    void setNullCategoriaAndGetCategoria() {
        Producto producto = new Producto();
        producto.setCategoria(null);
        assertNull(producto.getCategoria());
    }

    @Test
    void setPublicadorAndGetPublicador() {
        Producto producto = new Producto();
        User publicador = new User("alice", "secret", "Alice", "Smith", "alice@example.com");
        producto.setPublicador(publicador);
        assertEquals(publicador, producto.getPublicador());
    }

    @Test
    void setNullPublicadorAndGetPublicador() {
        Producto producto = new Producto();
        producto.setPublicador(null);
        assertNull(producto.getPublicador());
    }

    @Test
    void setVersionAndGetVersion() {
        Producto producto = new Producto();
        producto.setVersion(1L);
        assertEquals(1L, producto.getVersion());
    }

    @Test
    void setNullVersionAndGetVersion() {
        Producto producto = new Producto();
        producto.setVersion(null);
        assertNull(producto.getVersion());
    }

    @Test
    void setPujaGanadoraAndGetPujaGanadora() {
        Producto producto = new Producto();
        Puja puja = new Puja();
        producto.setPujaGanadora(puja);
        assertEquals(puja, producto.getPujaGanadora());
    }

    @Test
    void setNullPujaGanadoraAndGetPujaGanadora() {
        Producto producto = new Producto();
        producto.setPujaGanadora(null);
        assertNull(producto.getPujaGanadora());
    }
}
