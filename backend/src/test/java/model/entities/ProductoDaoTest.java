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
class ProductoDaoTest {

    @Autowired
    private ProductoDao productoDao;

    @Autowired
    private CategoriaDao categoriaDao;

    @Autowired
    private UserService userService;

    @Test
    void buscaProductosDelPublicadorOrdenadosYPorPaginas() throws DuplicateInstanceException {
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

        Producto productoRecuperado = productoDao.findById(tercero.getId()).orElseThrow();
        Slice<Producto> primeraPagina = productoDao
                .findByPublicadorOrderByFechaFinPujaDesc(publicador, PageRequest.of(0, 2));
        Slice<Producto> segundaPagina = productoDao
                .findByPublicadorOrderByFechaFinPujaDesc(publicador, PageRequest.of(1, 2));

        assertEquals(tercero.getNombre(), productoRecuperado.getNombre());
        assertEquals(categoria.getId(), productoRecuperado.getCategoria().getId());
        assertEquals(publicador.getId(), productoRecuperado.getPublicador().getId());
        assertEquals(List.of(tercero.getId(), segundo.getId()),
                primeraPagina.getContent().stream().map(Producto::getId).toList());
        assertTrue(primeraPagina.hasNext());
        assertEquals(List.of(primero.getId()),
                segundaPagina.getContent().stream().map(Producto::getId).toList());
        assertFalse(segundaPagina.hasNext());
    }

    private Producto guardarProducto(String nombre, LocalDateTime fechaFinPuja,
                                     Categoria categoria, User publicador) {
        Producto producto = new Producto(nombre, "Descripción", fechaFinPuja.minusMinutes(60),
                fechaFinPuja, 100.0, 100.0, "Envío", categoria, publicador);
        return productoDao.save(producto);
    }
}
