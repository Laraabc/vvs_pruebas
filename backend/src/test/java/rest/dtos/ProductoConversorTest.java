package rest.dtos;

import es.udc.paproject.backend.model.entities.Categoria;
import es.udc.paproject.backend.model.entities.Producto;
import es.udc.paproject.backend.model.entities.Puja;
import es.udc.paproject.backend.model.entities.User;
import es.udc.paproject.backend.rest.dtos.DetallesProductoDto;
import es.udc.paproject.backend.rest.dtos.ProductoConversor;
import es.udc.paproject.backend.rest.dtos.ResumenProductoDto;
import net.jqwik.api.Arbitraries;
import net.jqwik.api.Arbitrary;
import net.jqwik.api.ForAll;
import net.jqwik.api.Provide;
import net.jqwik.api.Property;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ProductoConversorTest {

    @Property
    void convierteLosCamposDelProductoADetalles(
            @ForAll("identificadores") long id,
            @ForAll("nombres") String nombre,
            @ForAll boolean tienePujas) {
        LocalDateTime fechaPublicacion = LocalDateTime.now().withNano(0);
        Categoria categoria = new Categoria("categoria");
        categoria.setId(id + 1);
        User publicador = new User("usuario", "password", "Nombre", "Apellido", "u@ejemplo.com");
        Producto producto = new Producto(id, nombre, "descripcion", fechaPublicacion,
                fechaPublicacion.plusMinutes(120).plusSeconds(30), 25.5, 40.75,
                "envio", categoria, publicador);
        if (tienePujas) {
            producto.setPujaGanadora(new Puja());
        }

        DetallesProductoDto dto = ProductoConversor.toDetallesProductoDto(producto);

        assertEquals(id, dto.getId());
        assertEquals(nombre, dto.getNombre());
        assertEquals("descripcion", dto.getDescripcion());
        assertEquals(categoria.getId(), dto.getIdCategoria());
        assertEquals(publicador.getUserName(), dto.getPublicador());
        assertEquals(fechaPublicacion, dto.getFechaPublicacion());
        assertEquals(120L, dto.getTiempoRestante());
        assertEquals(25.5, dto.getPrecioSalida());
        assertEquals(40.75, dto.getValorActual());
        assertEquals("envio", dto.getInformacionEnvio());
        assertEquals(tienePujas, dto.getTienePujas());
    }

    @Property
    void convierteListaDeResumenesConservandoElOrden(
            @ForAll("identificadores") long primerId,
            @ForAll("identificadores") long segundoId) {
        Categoria categoria = new Categoria("categoria");
        categoria.setId(7L);
        LocalDateTime fechaFin = LocalDateTime.now().withNano(0).plusMinutes(120).plusSeconds(30);
        Producto primero = producto(primerId, "primero", categoria, fechaFin);
        Producto segundo = producto(segundoId, "segundo", categoria, fechaFin);

        List<ResumenProductoDto> dtos =
                ProductoConversor.toResumenProductoDtos(List.of(primero, segundo));

        assertEquals(2, dtos.size());
        assertEquals(primerId, dtos.get(0).getId());
        assertEquals("primero", dtos.get(0).getNombre());
        assertEquals(7L, dtos.get(0).getCategoriaId());
        assertEquals(120, dtos.get(0).getMinutosRestantes());
        assertEquals(15.0, dtos.get(0).getPrecioActual());
        assertEquals(segundoId, dtos.get(1).getId());
        assertEquals("segundo", dtos.get(1).getNombre());
    }

    @Test
    void convierteListaVaciaEnListaVacia() {
        assertEquals(List.of(), ProductoConversor.toResumenProductoDtos(List.of()));
    }

    private Producto producto(Long id, String nombre, Categoria categoria, LocalDateTime fechaFin) {
        Producto producto = new Producto();
        producto.setId(id);
        producto.setNombre(nombre);
        producto.setCategoria(categoria);
        producto.setFechaFinPuja(fechaFin);
        producto.setValorActual(15.0);
        return producto;
    }

    @Provide
    Arbitrary<Long> identificadores() {
        return Arbitraries.longs().between(1L, 1_000_000L);
    }

    @Provide
    Arbitrary<String> nombres() {
        return Arbitraries.strings().alpha().ofMinLength(1).ofMaxLength(60);
    }
}
