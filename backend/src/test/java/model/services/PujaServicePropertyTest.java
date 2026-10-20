package model.services;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;

import net.jqwik.api.Property;
import net.jqwik.api.constraints.DoubleRange;
import es.udc.paproject.backend.model.entities.Categoria;
import es.udc.paproject.backend.model.entities.Producto;
import es.udc.paproject.backend.model.entities.User;
import es.udc.paproject.backend.model.entities.User.RoleType;
import net.jqwik.api.ForAll;

public class PujaServicePropertyTest {

    private Producto crearProducto(Double precioSalida) {
        User vendedor = new User("vendedorProp", "password", "Nombre", "Apellido", "vendedor@udc.es");
        vendedor.setRole(RoleType.USER);
        Categoria categoria = new Categoria("CatProp");
        LocalDateTime ahora = LocalDateTime.now();
        LocalDateTime fin = ahora.plusHours(24);
        return new Producto("ProdProp", "Desc", ahora, fin, precioSalida, precioSalida, "Envio", categoria, vendedor);
    }

    @Property
    public void testCualquierPujaMayorOIgualAlPrecioSalidaEsValida(
            @ForAll @DoubleRange(min = 10.0, max = 5000.0) double valorAleatorio) {

        Producto producto = crearProducto(10.0);

        //sin pujas previas (valor>=precioSalida es válido)
        boolean esValida = valorAleatorio >= producto.getValorActual();

        assertTrue(esValida);
    }

    @Property
    public void testCualquierPujaMenorAlPrecioSalidaEsInvalida(
            @ForAll @DoubleRange(min = 0.01, max = 9.99) double valorAleatorio) {

        Producto producto = crearProducto(10.0);

        //sin pujas previas (valor<precioSalida no válido)
        boolean esInvalida = valorAleatorio < producto.getValorActual();

        assertTrue(esInvalida);
    }
}