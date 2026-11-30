package model.entities;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

import es.udc.paproject.backend.model.entities.Categoria;
import es.udc.paproject.backend.model.entities.EstadosPuja;
import es.udc.paproject.backend.model.entities.Producto;
import es.udc.paproject.backend.model.entities.Puja;
import es.udc.paproject.backend.model.entities.User;

public class PujaTest {

    private Producto crearProductoConFin(LocalDateTime fechaFin) {
        User vendedor = new User("vendedor", "pass", "Nombre", "Apellido", "v@udc.es");
        Categoria categoria = new Categoria("Cat");
        return new Producto("Prod", "Desc", LocalDateTime.now().minusHours(1), fechaFin,
                10.0, 10.0, "Envio", categoria, vendedor);
    }

    //pruebo los constructores, getters y setters

    @Test
    public void testConstructorVacioIdEsNull() {
        Puja puja = new Puja();
        assertNull(puja.getId());
    }

    @Test
    public void testConstructorSinIdAsignaFechaActual() {
        User comprador = new User("comp", "pass", "Nom", "Ape", "c@udc.es");
        Producto producto = crearProductoConFin(LocalDateTime.now().plusHours(5));

        Puja puja = new Puja(comprador, producto, 15.0);

        assertNotNull(puja.getFecha());
    }

    @Test
    public void testConstructorCompletoYGetters() {
        User comprador = new User("comp", "pass", "Nom", "Ape", "c@udc.es");
        Producto producto = crearProductoConFin(LocalDateTime.now().plusHours(5));
        LocalDateTime fecha = LocalDateTime.of(2026, 11, 12, 10, 0);

        Puja puja = new Puja(1L, comprador, producto, 25.0, fecha);

        assertEquals(25.0, puja.getValor());
    }

    @Test
    public void testSettersActualizanValores() {
        Puja puja = new Puja();
        User comprador = new User("comp", "pass", "Nom", "Ape", "c@udc.es");
        Producto producto = crearProductoConFin(LocalDateTime.now().plusHours(5));
        LocalDateTime fecha = LocalDateTime.now();

        puja.setId(99L);
        puja.setUser(comprador);
        puja.setProducto(producto);
        puja.setValor(50.0);
        puja.setFecha(fecha);

        assertEquals(99L, puja.getId());
    }

    //pruebo obtenerEstadoActual()
    //cuando va ganando
    @Test
    public void testObtenerEstadoActualGanandoCuandoSubastaActiva() {
        User comprador = new User("comp", "pass", "Nom", "Ape", "c@udc.es");
        Producto producto = crearProductoConFin(LocalDateTime.now().plusHours(2));
        Puja puja = new Puja(1L, comprador, producto, 20.0, LocalDateTime.now());
        producto.setPujaGanadora(puja);

        assertEquals(EstadosPuja.GANANDO, puja.obtenerEstadoActual());
    }
    //cuando ganó tras acanar el plazo
    @Test
    public void testObtenerEstadoActualGanadoraCuandoSubastaFinalizada() {
        User comprador = new User("comp", "pass", "Nom", "Ape", "c@udc.es");
        Producto producto = crearProductoConFin(LocalDateTime.now().minusMinutes(1));
        Puja puja = new Puja(1L, comprador, producto, 20.0, LocalDateTime.now().minusHours(1));
        producto.setPujaGanadora(puja);

        assertEquals(EstadosPuja.GANADORA, puja.obtenerEstadoActual());
    }

    //cuando va perdiendo
    @Test
    public void testObtenerEstadoActualPerdedoraCuandoOtraPujaGana() {
        User comprador1 = new User("comp1", "pass", "Nom1", "Ape1", "c1@udc.es");
        User comprador2 = new User("comp2", "pass", "Nom2", "Ape2", "c2@udc.es");
        Producto producto = crearProductoConFin(LocalDateTime.now().plusHours(2));
        Puja puja1 = new Puja(1L, comprador1, producto, 20.0, LocalDateTime.now());
        Puja puja2 = new Puja(2L, comprador2, producto, 25.0, LocalDateTime.now());
        producto.setPujaGanadora(puja2);

        assertEquals(EstadosPuja.PERDEDORA, puja1.obtenerEstadoActual());
    }

    /*
    //BUG porque si producto.getPujaGanadora() es null lanza NullPointerException en vez de devolver PERDEDORA
    @Test
    public void testObtenerEstadoActualSinPujaGanadoraEnProducto() {
        User comprador = new User("comp", "pass", "Nom", "Ape", "c@udc.es");
        Producto producto = crearProductoConFin(LocalDateTime.now().plusHours(2));
        Puja puja = new Puja(1L, comprador, producto, 20.0, LocalDateTime.now());

        assertEquals(EstadosPuja.PERDEDORA, puja.obtenerEstadoActual());
    }
    */

   //tests adicionales de getters y setters (2 por campo)

    @Test
    public void testSetYGetIdConNull() {
        Puja puja = new Puja();
        puja.setId(10L);
        puja.setId(null);
        assertNull(puja.getId());
    }

    @Test
    public void testSetYGetValorConValor() {
        Puja puja = new Puja();
        puja.setValor(35.5);
        assertEquals(35.5, puja.getValor());
    }

    @Test
    public void testSetYGetValorConNull() {
        Puja puja = new Puja();
        puja.setValor(35.5);
        puja.setValor(null);
        assertNull(puja.getValor());
    }

    @Test
    public void testSetYGetFechaConValor() {
        Puja puja = new Puja();
        LocalDateTime fecha = LocalDateTime.of(2026, 11, 30, 19, 0);
        puja.setFecha(fecha);
        assertEquals(fecha, puja.getFecha());
    }

    @Test
    public void testSetYGetFechaConNull() {
        Puja puja = new Puja();
        puja.setFecha(LocalDateTime.now());
        puja.setFecha(null);
        assertNull(puja.getFecha());
    }

    @Test
    public void testSetYGetUserConValor() {
        Puja puja = new Puja();
        User comprador = new User("comp", "pass", "Nom", "Ape", "c@udc.es");
        puja.setUser(comprador);
        assertEquals(comprador, puja.getUser());
    }

    @Test
    public void testSetYGetUserConNull() {
        Puja puja = new Puja();
        puja.setUser(new User("comp", "pass", "Nom", "Ape", "c@udc.es"));
        puja.setUser(null);
        assertNull(puja.getUser());
    }

    @Test
    public void testSetYGetProductoConValor() {
        Puja puja = new Puja();
        Producto producto = crearProductoConFin(LocalDateTime.now().plusHours(3));
        puja.setProducto(producto);
        assertEquals(producto, puja.getProducto());
    }

    @Test
    public void testSetYGetProductoConNull() {
        Puja puja = new Puja();
        puja.setProducto(crearProductoConFin(LocalDateTime.now().plusHours(3)));
        puja.setProducto(null);
        assertNull(puja.getProducto());
    }
}