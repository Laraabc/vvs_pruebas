package model.entities;

import es.udc.paproject.backend.Application;
import es.udc.paproject.backend.model.entities.Categoria;
import es.udc.paproject.backend.model.entities.CategoriaDao;
import es.udc.paproject.backend.model.entities.Producto;
import es.udc.paproject.backend.model.entities.ProductoDao;
import es.udc.paproject.backend.model.entities.User;
import es.udc.paproject.backend.model.exceptions.DuplicateInstanceException;
import es.udc.paproject.backend.model.services.UserService;
import net.jqwik.api.Arbitraries;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(classes = Application.class)
@ActiveProfiles("test")
@Transactional
class ProductoDaoIntegrationTest {

    @Autowired
    private ProductoDao productoDao;

    @Autowired
    private CategoriaDao categoriaDao;

    @Autowired
    private UserService userService;

    @Test
    void buscaProductoPorId() throws DuplicateInstanceException {
        List<Producto> productos = guardarProductos();
        Producto recuperado = productoDao.findById(productos.get(2).getId()).orElseThrow();
        assertEquals(productos.get(2).getNombre(), recuperado.getNombre());
    }

    @Test
    void buscaProductosOrdenadosPorFechaFinDescendente() throws DuplicateInstanceException {
        List<Producto> productos = guardarProductos();
        Slice<Producto> resultado = productoDao
                .findByPublicadorOrderByFechaFinPujaDesc(productos.get(0).getPublicador(),
                        PageRequest.of(0, 3));
        assertEquals(List.of(productos.get(2).getId(), productos.get(1).getId(),
                productos.get(0).getId()),
                resultado.getContent().stream().map(Producto::getId).toList());
    }

    @Test
    void primeraPaginaContieneLosDosProductosMasRecientes() throws DuplicateInstanceException {
        List<Producto> productos = guardarProductos();
        Slice<Producto> resultado = productoDao
                .findByPublicadorOrderByFechaFinPujaDesc(productos.get(0).getPublicador(),
                        PageRequest.of(0, 2));
        assertEquals(List.of(productos.get(2).getId(), productos.get(1).getId()),
                resultado.getContent().stream().map(Producto::getId).toList());
    }

    @Test
    void primeraPaginaIndicaQueHayMasResultados() throws DuplicateInstanceException {
        List<Producto> productos = guardarProductos();
        Slice<Producto> resultado = productoDao
                .findByPublicadorOrderByFechaFinPujaDesc(productos.get(0).getPublicador(),
                        PageRequest.of(0, 2));
        assertTrue(resultado.hasNext());
    }

    @Test
    void segundaPaginaContieneElProductoRestante() throws DuplicateInstanceException {
        List<Producto> productos = guardarProductos();
        Slice<Producto> resultado = productoDao
                .findByPublicadorOrderByFechaFinPujaDesc(productos.get(0).getPublicador(),
                        PageRequest.of(1, 2));
        assertEquals(List.of(productos.get(0).getId()),
                resultado.getContent().stream().map(Producto::getId).toList());
    }

    @Test
    void segundaPaginaIndicaQueNoHayMasResultados() throws DuplicateInstanceException {
        List<Producto> productos = guardarProductos();
        Slice<Producto> resultado = productoDao
                .findByPublicadorOrderByFechaFinPujaDesc(productos.get(0).getPublicador(),
                        PageRequest.of(1, 2));
        assertFalse(resultado.hasNext());
    }

    private List<Producto> guardarProductos() throws DuplicateInstanceException {
        String sufijo = Arbitraries.strings().alpha().ofMinLength(12).ofMaxLength(12).sample();
        User publicador = new User(
                "usuario" + sufijo, "password", "Nombre", "Apellido", sufijo + "@ejemplo.com");
        userService.signUp(publicador);
        Categoria categoria = categoriaDao.save(new Categoria("categoria" + sufijo));
        LocalDateTime fechaBase = LocalDateTime.now().withNano(0);

        Producto primero = guardarProducto("primero" + sufijo, fechaBase.plusMinutes(10),
                categoria, publicador);
        Producto segundo = guardarProducto("segundo" + sufijo, fechaBase.plusMinutes(20),
                categoria, publicador);
        Producto tercero = guardarProducto("tercero" + sufijo, fechaBase.plusMinutes(30),
                categoria, publicador);

        return List.of(primero, segundo, tercero);
    }

    private Producto guardarProducto(String nombre, LocalDateTime fechaFinPuja,
                                     Categoria categoria, User publicador) {
        Producto producto = new Producto(nombre, "Descripción", fechaFinPuja.minusMinutes(60),
                fechaFinPuja, 100.0, 100.0, "Envío", categoria, publicador);
        return productoDao.save(producto);
    }
}
