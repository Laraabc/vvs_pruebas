package model.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.test.util.ReflectionTestUtils;

import es.udc.paproject.backend.model.entities.Categoria;
import es.udc.paproject.backend.model.entities.Producto;
import es.udc.paproject.backend.model.entities.ProductoDao;
import es.udc.paproject.backend.model.entities.Puja;
import es.udc.paproject.backend.model.entities.PujaDao;
import es.udc.paproject.backend.model.entities.User;
import es.udc.paproject.backend.model.exceptions.PujaValorNoValidoException;
import es.udc.paproject.backend.model.services.PermissionChecker;
import es.udc.paproject.backend.model.services.PujaServiceImpl;
import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.constraints.DoubleRange;

public class PujaServicePropertiesTest {

    private PujaServiceImpl crearServicioConMockProducto(double precioSalida, Double valorActual) throws Exception {
        PujaServiceImpl service = new PujaServiceImpl();
        PermissionChecker permissionChecker = mock(PermissionChecker.class);
        ProductoDao productoDao = mock(ProductoDao.class);
        PujaDao pujaDao = mock(PujaDao.class);

        ReflectionTestUtils.setField(service, "permissionChecker", permissionChecker);
        ReflectionTestUtils.setField(service, "productoDao", productoDao);
        ReflectionTestUtils.setField(service, "pujaDao", pujaDao);

        User vendedor = new User("vendedor", "pass", "V", "U", "v@udc.es");
        vendedor.setId(1L);
        User pujador = new User("pujador", "pass", "P", "U", "p@udc.es");
        pujador.setId(2L);

        Categoria cat = new Categoria("Tecnologia");
        cat.setId(1L);

        Producto producto = new Producto("Portatil", "Desc",
                LocalDateTime.now().minusDays(1),
                LocalDateTime.now().plusDays(2),
                precioSalida, precioSalida, "Envio", cat, vendedor);
        producto.setId(10L);
        if (valorActual != null) {
            producto.setValorActual(valorActual);
        }

        when(permissionChecker.checkUser(2L)).thenReturn(pujador);
        when(productoDao.findById(10L)).thenReturn(Optional.of(producto));
        when(pujaDao.save(any(Puja.class))).thenAnswer(inv -> {
            Puja p = inv.getArgument(0);
            p.setId(100L);
            return p;
        });

        return service;
    }

    @Property(tries = 50)
    void primeraPujaMayorOIgualAlPrecioSalidaDevuelvePujaNoNula(
            @ForAll @DoubleRange(min = 10.0, max = 5000.0) double valorPuja) throws Exception {

        PujaServiceImpl service = crearServicioConMockProducto(10.0, null);
        Puja resultado = service.insertarPuja(valorPuja, 10L, 2L);

        assertNotNull(resultado);
    }

    @Property(tries = 50)
    void primeraPujaMayorOIgualAlPrecioSalidaConservaValorPujado(
            @ForAll @DoubleRange(min = 10.0, max = 5000.0) double valorPuja) throws Exception {

        PujaServiceImpl service = crearServicioConMockProducto(10.0, null);
        Puja resultado = service.insertarPuja(valorPuja, 10L, 2L);

        assertEquals(valorPuja, resultado.getValor(), 0.0001);
    }

    @Property(tries = 50)
    void primeraPujaMayorOIgualAlPrecioSalidaMantieneValorActualEnPrecioSalida(
            @ForAll @DoubleRange(min = 10.0, max = 5000.0) double valorPuja) throws Exception {

        PujaServiceImpl service = crearServicioConMockProducto(10.0, null);
        Puja resultado = service.insertarPuja(valorPuja, 10L, 2L);

        assertEquals(10.0, resultado.getProducto().getValorActual(), 0.0001);
    }

    @Property(tries = 50)
    void pujaEstrictamenteMenorAlValorActualSiempreLanzaExcepcion(
            @ForAll @DoubleRange(min = 0.01, max = 49.99) double valorPuja) throws Exception {

        PujaServiceImpl service = crearServicioConMockProducto(10.0, 50.0);

        assertThrows(PujaValorNoValidoException.class,
                () -> service.insertarPuja(valorPuja, 10L, 2L));
    }
}