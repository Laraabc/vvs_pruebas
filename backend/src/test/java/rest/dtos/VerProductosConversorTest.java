package rest.dtos;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import es.udc.paproject.backend.model.entities.Categoria;
import es.udc.paproject.backend.model.entities.Producto;
import es.udc.paproject.backend.model.entities.Puja;
import es.udc.paproject.backend.model.entities.User;
import es.udc.paproject.backend.rest.dtos.VerProductoDto;
import es.udc.paproject.backend.rest.dtos.verProductosConversor;
import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.constraints.IntRange;
import net.jqwik.api.constraints.LongRange;

class VerProductosConversorTest {

    private static final long MARGEN_SEGUNDOS = 30;

    private Producto createProducto(Long id, String nombre, Double valorActual, LocalDateTime fechaFinPuja) {
        LocalDateTime now = LocalDateTime.now();
        Categoria categoria = new Categoria("Electronics");
        User publicador = new User("seller", "password", "Seller", "User", "seller@example.com");
        return new Producto(id, nombre, "description", now.minusDays(1), fechaFinPuja,
                10.0, valorActual, "24h shipping", categoria, publicador);
    }

    private Producto  createProductoQueTerminaEnMinutos(long minutos) {
        LocalDateTime fechaFin = LocalDateTime.now().plusMinutes(minutos).plusSeconds(MARGEN_SEGUNDOS);
        return createProducto(10L, "Phone", 100.0, fechaFin);
    }

    private Producto createProductoTerminadoHaceMinutos(long minutos) {
        LocalDateTime fechaFin = LocalDateTime.now().minusMinutes(minutos).minusSeconds(MARGEN_SEGUNDOS);
        return createProducto(10L, "Phone", 100.0, fechaFin);
    }

    private Producto createProductoConPujaGanadora(String emailGanador) {
        Producto producto = createProductoQueTerminaEnMinutos(60);
        User ganador = new User("winner", "password", "Winner", "User", emailGanador);
        producto.setPujaGanadora(new Puja(ganador, producto, 150.0));
        return producto;
    }

    private VerProductoDto convertirUno(Producto producto) {
        return verProductosConversor.toVerProductoDtos(List.of(producto)).get(0);
    }

    @Test
    void testToVerProductoDtosWithEmptyList() {
        List<VerProductoDto> result = verProductosConversor.toVerProductoDtos(List.of());

        assertTrue(result.isEmpty());
    }

    @Test
    void testToVerProductoDtosReturnsOneDtoPerProducto() {
        List<Producto> productos = List.of(createProductoQueTerminaEnMinutos(10),
                createProductoQueTerminaEnMinutos(20), createProductoQueTerminaEnMinutos(30));

        List<VerProductoDto> result = verProductosConversor.toVerProductoDtos(productos);

        assertEquals(3, result.size());
    }

    @Test
    void testToVerProductoDtosKeepsOrder() {
        LocalDateTime fechaFin = LocalDateTime.now().plusDays(1);
        List<Producto> productos = List.of(createProducto(1L, "Lamp", 20.0, fechaFin),
                createProducto(2L, "Phone", 100.0, fechaFin));

        List<VerProductoDto> result = verProductosConversor.toVerProductoDtos(productos);

        assertEquals(List.of("Lamp", "Phone"), result.stream().map(VerProductoDto::getNombre).toList());
    }

    @Test
    void testToVerProductoDtosCopiesNombre() {
        VerProductoDto result = convertirUno(createProductoQueTerminaEnMinutos(60));

        assertEquals("Phone", result.getNombre());
    }

    @Test
    void testToVerProductoDtosCopiesValorActual() {
        VerProductoDto result = convertirUno(createProductoQueTerminaEnMinutos(60));

        assertEquals(100.0, result.getPrecioActual());
    }

    @Test
    void testToVerProductoDtosBuildsEnlace() {
        VerProductoDto result = convertirUno(createProductoQueTerminaEnMinutos(60));

        assertEquals("/catalog/productos/10", result.getEnlace());
    }

    @Test
    void testToVerProductoDtosCalculatesMinutosRestantes() {
        VerProductoDto result = convertirUno(createProductoQueTerminaEnMinutos(60));

        assertEquals(60, result.getMinutosRestantesPuja());
    }

    @Test
    void testToVerProductoDtosWithPujaEnCursoIsNotFinalizada() {
        VerProductoDto result = convertirUno(createProductoQueTerminaEnMinutos(60));

        assertFalse(result.isFinalizada());
    }

    @Test
    void testToVerProductoDtosWithOneMinuteLeftIsNotFinalizada() {
        VerProductoDto result = convertirUno(createProductoQueTerminaEnMinutos(1));

        assertFalse(result.isFinalizada());
    }

    @Test
    void testToVerProductoDtosWithZeroMinutesLeftHasZeroMinutos() {
        VerProductoDto result = convertirUno(createProductoQueTerminaEnMinutos(0));

        assertEquals(0, result.getMinutosRestantesPuja());
    }

    @Test
    void testToVerProductoDtosWithZeroMinutesLeftIsFinalizada() {
        VerProductoDto result = convertirUno(createProductoQueTerminaEnMinutos(0));

        assertTrue(result.isFinalizada());
    }

    /*@Test
    void testToVerProductoDtosWithPujaTerminadaDoesNotHaveNegativeMinutos() {
        VerProductoDto result = convertirUno(createProductoTerminadoHaceMinutos(10));

        assertEquals(0, result.getMinutosRestantesPuja());
    }*/

    @Test
    void testToVerProductoDtosWithPujaTerminadaIsFinalizada() {
        VerProductoDto result = convertirUno(createProductoTerminadoHaceMinutos(10));

        assertTrue(result.isFinalizada());
    }

    @Test
    void testToVerProductoDtosWithoutPujaGanadoraHasNullCorreoGanador() {
        VerProductoDto result = convertirUno(createProductoQueTerminaEnMinutos(60));

        assertNull(result.getCorreoGanador());
    }

    @Test
    void testToVerProductoDtosWithPujaGanadoraHasCorreoGanador() {
        VerProductoDto result = convertirUno(createProductoConPujaGanadora("winner@example.com"));

        assertEquals("winner@example.com", result.getCorreoGanador());
    }

    /*@Test
    void testToVerProductoDtosWithPujaGanadoraWithoutUsuarioHasNullCorreoGanador() {
        Producto producto = createProductoQueTerminaEnMinutos(60);
        producto.setPujaGanadora(new Puja(null, producto, 150.0));

        VerProductoDto result = convertirUno(producto);

        assertNull(result.getCorreoGanador());
    }*/

    /*@Test
    void testToVerProductoDtosWithNullFechaFinPujaDoesNotThrow() {
        Producto producto = createProducto(10L, "Phone", 100.0, null);

        assertDoesNotThrow(() -> convertirUno(producto));
    }*/

    /*@Test
    void testToVerProductoDtosWithNullIdDoesNotBuildEnlaceWithNull() {
        Producto producto = createProducto(null, "Phone", 100.0, LocalDateTime.now().plusDays(1));

        VerProductoDto result = convertirUno(producto);

        assertFalse(result.getEnlace().endsWith("null"));
    }*/

    @Property(tries = 100)
    void propertyToVerProductoDtosKeepsListSize(@ForAll @IntRange(min = 0, max = 20) int numProductos) {
        List<Producto> productos = new ArrayList<>();
        for (int i = 0; i < numProductos; i++) {
            productos.add(createProductoQueTerminaEnMinutos(60));
        }   
        assertEquals(numProductos, verProductosConversor.toVerProductoDtos(productos).size());
    }

    @Property(tries = 100)
    void propertyToVerProductoDtosBuildsEnlaceFromId(@ForAll @LongRange(min = 1) long id) {
        Producto producto = createProducto(id, "Phone", 100.0, LocalDateTime.now().plusDays(1));

        assertEquals("/catalog/productos/" + id, convertirUno(producto).getEnlace());
    }
}
