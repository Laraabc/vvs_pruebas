package model.services;

import es.udc.paproject.backend.model.entities.Categoria;
import es.udc.paproject.backend.model.entities.CategoriaDao;
import es.udc.paproject.backend.model.entities.Producto;
import es.udc.paproject.backend.model.entities.ProductoDao;
import es.udc.paproject.backend.model.entities.User;
import es.udc.paproject.backend.model.exceptions.InstanceNotFoundException;
import es.udc.paproject.backend.model.services.PermissionChecker;
import es.udc.paproject.backend.model.services.ProductoServiceImpl;
import net.jqwik.api.Arbitraries;
import net.jqwik.api.Arbitrary;
import net.jqwik.api.ForAll;
import net.jqwik.api.Provide;
import net.jqwik.api.Property;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Duration;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ProductoServicePropertiesTest {

    @Test
    void buscarProductoDevuelveElProductoEncontrado() throws InstanceNotFoundException {
        Long productoId = 42L;
        Producto productoEsperado = new Producto();
        productoEsperado.setId(productoId);
        ProductoDao productoDao = mock(ProductoDao.class);
        ProductoServiceImpl servicio = new ProductoServiceImpl();

        ReflectionTestUtils.setField(servicio, "productoDao", productoDao);
        when(productoDao.findById(productoId)).thenReturn(Optional.of(productoEsperado));

        Producto productoObtenido = servicio.buscarProducto(productoId);

        assertSame(productoEsperado, productoObtenido);
        verify(productoDao).findById(productoId);
    }

    @Property
    void buscarProductoIndicaElIdentificadorCuandoNoExiste(
            @ForAll("idsDeProducto") Long productoId) {
        ProductoDao productoDao = mock(ProductoDao.class);
        ProductoServiceImpl servicio = new ProductoServiceImpl();
        ReflectionTestUtils.setField(servicio, "productoDao", productoDao);
        when(productoDao.findById(productoId)).thenReturn(Optional.empty());

        InstanceNotFoundException error = assertThrows(InstanceNotFoundException.class,
                () -> servicio.buscarProducto(productoId));

        assertEquals("project.entities.producto", error.getName());
        assertEquals(productoId, error.getKey());
        verify(productoDao).findById(productoId);
    }

    @Test
    void insertarProductoRechazaPublicadorInexistente() throws InstanceNotFoundException {
        Long publicadorId = 20L;
        PermissionChecker permissionChecker = mock(PermissionChecker.class);
        CategoriaDao categoriaDao = mock(CategoriaDao.class);
        ProductoDao productoDao = mock(ProductoDao.class);
        ProductoServiceImpl servicio = new ProductoServiceImpl();
        InstanceNotFoundException errorEsperado =
                new InstanceNotFoundException("project.entities.user", publicadorId);

        ReflectionTestUtils.setField(servicio, "permissionChecker", permissionChecker);
        ReflectionTestUtils.setField(servicio, "categoriaDao", categoriaDao);
        ReflectionTestUtils.setField(servicio, "productoDao", productoDao);
        when(permissionChecker.checkUser(publicadorId)).thenThrow(errorEsperado);

        InstanceNotFoundException error = assertThrows(
                InstanceNotFoundException.class,
                () -> servicio.insertarProducto("nombre", "descripcion", 30, 10.0,
                        "envio", 10L, publicadorId));

        assertEquals("project.entities.user", error.getName());
        assertEquals(publicadorId, error.getKey());
        verify(categoriaDao, never()).findById(any());
        verify(productoDao, never()).save(any(Producto.class));
    }

    @Test
    void insertarProductoRechazaCategoriaInexistente() throws InstanceNotFoundException {
        Long categoriaId = 10L;
        Long publicadorId = 20L;
        PermissionChecker permissionChecker = mock(PermissionChecker.class);
        CategoriaDao categoriaDao = mock(CategoriaDao.class);
        ProductoDao productoDao = mock(ProductoDao.class);
        ProductoServiceImpl servicio = new ProductoServiceImpl();
        User publicador = new User("usuario", "password", "Nombre", "Apellido", "u@ejemplo.com");

        ReflectionTestUtils.setField(servicio, "permissionChecker", permissionChecker);
        ReflectionTestUtils.setField(servicio, "categoriaDao", categoriaDao);
        ReflectionTestUtils.setField(servicio, "productoDao", productoDao);
        when(permissionChecker.checkUser(publicadorId)).thenReturn(publicador);
        when(categoriaDao.findById(categoriaId)).thenReturn(Optional.empty());

        InstanceNotFoundException error = assertThrows(
                InstanceNotFoundException.class,
                () -> servicio.insertarProducto("nombre", "descripcion", 30, 10.0,
                        "envio", categoriaId, publicadorId));

        assertEquals("project.entities.categoria", error.getName());
        assertEquals(categoriaId, error.getKey());
        verify(productoDao, never()).save(any(Producto.class));
    }

    @Property
    void insertarProductoConservaLosDatosGenerados(
            @ForAll("nombres") String nombre,
            @ForAll("duracionesEnMinutos") int duracionMinutos,
            @ForAll("precios") double precio) throws InstanceNotFoundException {
        Long categoriaId = 10L;
        Long publicadorId = 20L;
        Categoria categoria = new Categoria("categoria");
        User publicador = new User("usuario", "password", "Nombre", "Apellido", "u@ejemplo.com");
        PermissionChecker permissionChecker = mock(PermissionChecker.class);
        CategoriaDao categoriaDao = mock(CategoriaDao.class);
        ProductoDao productoDao = mock(ProductoDao.class);
        ProductoServiceImpl servicio = new ProductoServiceImpl();

        ReflectionTestUtils.setField(servicio, "permissionChecker", permissionChecker);
        ReflectionTestUtils.setField(servicio, "categoriaDao", categoriaDao);
        ReflectionTestUtils.setField(servicio, "productoDao", productoDao);
        when(permissionChecker.checkUser(publicadorId)).thenReturn(publicador);
        when(categoriaDao.findById(categoriaId)).thenReturn(Optional.of(categoria));
        when(productoDao.save(any(Producto.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Producto producto = servicio.insertarProducto(nombre, "descripcion", duracionMinutos,
                precio, "informacion de envio", categoriaId, publicadorId);

        assertEquals(nombre, producto.getNombre());
        assertEquals("descripcion", producto.getDescripcion());
        assertEquals(precio, producto.getPrecioSalida());
        assertEquals(precio, producto.getValorActual());
        assertEquals("informacion de envio", producto.getInformacionEnvio());
        assertSame(categoria, producto.getCategoria());
        assertSame(publicador, producto.getPublicador());

        long minutosEntreFechas = Duration.between(
                producto.getFechaPublicacion(), producto.getFechaFinPuja()).toMinutes();
        assertTrue(minutosEntreFechas == duracionMinutos
                        || minutosEntreFechas == duracionMinutos - 1,
                "La subasta debe durar los minutos solicitados (con posible truncado de reloj)");
        verify(productoDao).save(producto);
    }

    @Provide
    Arbitrary<String> nombres() {
        return Arbitraries.strings().alpha().ofMinLength(1).ofMaxLength(60);
    }

    @Provide
    Arbitrary<Integer> duracionesEnMinutos() {
        return Arbitraries.integers().between(2, 1440);
    }

    @Provide
    Arbitrary<Double> precios() {
        return Arbitraries.integers().between(1, 100_000_000)
                .map(cantidadEnCentimos -> cantidadEnCentimos / 100.0);
    }

    @Provide
    Arbitrary<Long> idsDeProducto() {
        return Arbitraries.longs().between(1L, Long.MAX_VALUE);
    }
}
