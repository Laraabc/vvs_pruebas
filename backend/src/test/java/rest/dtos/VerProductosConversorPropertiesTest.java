package rest.dtos;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import es.udc.paproject.backend.model.entities.Categoria;
import es.udc.paproject.backend.model.entities.Producto;
import es.udc.paproject.backend.model.entities.User;
import es.udc.paproject.backend.rest.dtos.VerProductoDto;
import es.udc.paproject.backend.rest.dtos.verProductosConversor;
import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.constraints.IntRange;
import net.jqwik.api.constraints.LongRange;

class VerProductosConversorPropertiesTest {

    private static final long MARGEN_SEGUNDOS = 30;

    private Producto createProducto(Long id, String nombre, Double valorActual, LocalDateTime fechaFinPuja) {
        LocalDateTime now = LocalDateTime.now();
        Categoria categoria = new Categoria("Electronics");
        User publicador = new User("seller", "password", "Seller", "User", "seller@example.com");
        return new Producto(id, nombre, "description", now.minusDays(1), fechaFinPuja,
                10.0, valorActual, "24h shipping", categoria, publicador);
    }

    private Producto createProductoQueTerminaEnMinutos(long minutos) {
        LocalDateTime fechaFin = LocalDateTime.now().plusMinutes(minutos).plusSeconds(MARGEN_SEGUNDOS);
        return createProducto(10L, "Phone", 100.0, fechaFin);
    }

    private VerProductoDto convertirUno(Producto producto) {
        return verProductosConversor.toVerProductoDtos(List.of(producto)).get(0);
    }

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
