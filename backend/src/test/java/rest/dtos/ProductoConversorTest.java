package rest.dtos;

import es.udc.paproject.backend.model.entities.Categoria;
import es.udc.paproject.backend.model.entities.Producto;
import es.udc.paproject.backend.model.entities.Puja;
import es.udc.paproject.backend.model.entities.User;
import es.udc.paproject.backend.rest.dtos.DetallesProductoDto;
import es.udc.paproject.backend.rest.dtos.ProductoConversor;
import es.udc.paproject.backend.rest.dtos.ResumenProductoDto;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProductoConversorTest {

    @Test
    void toDetallesMapsId() {
        assertEquals(1L, ProductoConversor.toDetallesProductoDto(producto(true)).getId());
    }

    @Test
    void toDetallesMapsNombre() {
        assertEquals("Producto", ProductoConversor.toDetallesProductoDto(producto(true)).getNombre());
    }

    @Test
    void toDetallesMapsDescripcion() {
        assertEquals("Descripción", ProductoConversor.toDetallesProductoDto(producto(true)).getDescripcion());
    }

    @Test
    void toDetallesMapsCategoriaId() {
        assertEquals(2L, ProductoConversor.toDetallesProductoDto(producto(true)).getIdCategoria());
    }

    @Test
    void toDetallesMapsPublicador() {
        assertEquals("vendedor", ProductoConversor.toDetallesProductoDto(producto(true)).getPublicador());
    }

    @Test
    void toDetallesMapsFechaPublicacion() {
        assertEquals(FECHA_PUBLICACION,
                ProductoConversor.toDetallesProductoDto(producto(true)).getFechaPublicacion());
    }

    @Test
    void toDetallesMapsTiempoRestante() {
        Long tiempo = ProductoConversor.toDetallesProductoDto(producto(true)).getTiempoRestante();
        assertTrue(tiempo >= 119 && tiempo <= 120);
    }

    @Test
    void toDetallesMapsPrecioSalida() {
        assertEquals(10.5, ProductoConversor.toDetallesProductoDto(producto(true)).getPrecioSalida());
    }

    @Test
    void toDetallesMapsValorActual() {
        assertEquals(12.5, ProductoConversor.toDetallesProductoDto(producto(true)).getValorActual());
    }

    @Test
    void toDetallesMapsInformacionEnvio() {
        assertEquals("Envío", ProductoConversor.toDetallesProductoDto(producto(true)).getInformacionEnvio());
    }

    @Test
    void toDetallesMapsTienePujas() {
        assertEquals(true, ProductoConversor.toDetallesProductoDto(producto(true)).getTienePujas());
    }

    @Test
    void toDetallesMapsFalseWhenNoBids() {
        assertEquals(false, ProductoConversor.toDetallesProductoDto(producto(false)).getTienePujas());
    }

    @Test
    void toResumenMapsFirstProductId() {
        assertEquals(1L, resumenes().get(0).getId());
    }

    @Test
    void toResumenMapsSecondProductId() {
        assertEquals(2L, resumenes().get(1).getId());
    }

    @Test
    void toResumenMapsNombre() {
        assertEquals("Producto", resumenes().get(0).getNombre());
    }

    @Test
    void toResumenMapsCategoriaId() {
        assertEquals(2L, resumenes().get(0).getCategoriaId());
    }

    @Test
    void toResumenMapsMinutosRestantes() {
        int minutos = resumenes().get(0).getMinutosRestantes();
        assertTrue(minutos >= 119 && minutos <= 120);
    }

    @Test
    void toResumenMapsPrecioActual() {
        assertEquals(12.5, resumenes().get(0).getPrecioActual());
    }

    @Test
    void toResumenPreservesOrder() {
        assertEquals(List.of(1L, 2L), resumenes().stream().map(ResumenProductoDto::getId).toList());
    }

    @Test
    void toResumenMapsEmptyList() {
        assertEquals(List.of(), ProductoConversor.toResumenProductoDtos(List.of()));
    }

    private static final LocalDateTime FECHA_PUBLICACION = LocalDateTime.of(2026, 1, 1, 10, 0);

    private Producto producto(boolean tienePuja) {
        Categoria categoria = new Categoria("Categoría");
        categoria.setId(2L);
        User publicador = new User("vendedor", "secret", "Nombre", "Apellido", "v@example.com");
        Producto producto = new Producto(1L, "Producto", "Descripción", FECHA_PUBLICACION,
                LocalDateTime.now().plusMinutes(120).withNano(0), 10.5, 12.5,
                "Envío", categoria, publicador);
        if (tienePuja) {
            producto.setPujaGanadora(new Puja());
        }
        return producto;
    }

    private List<ResumenProductoDto> resumenes() {
        Categoria categoria = new Categoria("Categoría");
        categoria.setId(2L);
        LocalDateTime fin = LocalDateTime.now().plusMinutes(120).withNano(0);
        Producto primero = producto(1L, "Producto", categoria, fin);
        Producto segundo = producto(2L, "Otro", categoria, fin);
        return ProductoConversor.toResumenProductoDtos(List.of(primero, segundo));
    }

    private Producto producto(Long id, String nombre, Categoria categoria, LocalDateTime fin) {
        return new Producto(id, nombre, "Descripción", FECHA_PUBLICACION, fin,
                10.5, 12.5, "Envío",
                categoria, new User("vendedor", "secret", "Nombre", "Apellido", "v@example.com"));
    }
}
