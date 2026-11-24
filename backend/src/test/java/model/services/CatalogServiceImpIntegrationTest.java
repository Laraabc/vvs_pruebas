package model.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import es.udc.paproject.backend.Application;
import es.udc.paproject.backend.model.entities.Categoria;
import es.udc.paproject.backend.model.entities.CategoriaDao;
import es.udc.paproject.backend.model.entities.Producto;
import es.udc.paproject.backend.model.entities.ProductoDao;
import es.udc.paproject.backend.model.entities.User;
import es.udc.paproject.backend.model.entities.UserDao;
import es.udc.paproject.backend.model.exceptions.InstanceNotFoundException;
import es.udc.paproject.backend.model.services.Block;
import es.udc.paproject.backend.model.services.CatalogService;

@SpringBootTest(classes = Application.class)
@ActiveProfiles("test")
@Transactional
class CatalogServiceImpIntegrationTest {

    private static final Long NON_EXISTENT_ID = Long.valueOf(-1);

    @Autowired
    private CatalogService catalogService;

    @Autowired
    private CategoriaDao categoriaDao;

    @Autowired
    private ProductoDao productoDao;

    @Autowired
    private UserDao userDao;

    private User publicador;
    private Categoria categoria1;
    private Categoria categoria2;
    private Producto producto1;
    private Producto producto2;
    private Producto producto3;
    private Producto producto4;

    @BeforeEach
    void setUp() {
        categoria1 = new Categoria("Electronics");
        categoria2 = new Categoria("Home");

        publicador = new User("publisher", "password", "Pub", "Lisher", "publisher@example.com");
        publicador.setRole(User.RoleType.USER);
        LocalDateTime now = LocalDateTime.now();

        producto1 = new Producto("Phone", "Phone description", now, now.plusDays(2),
                100.0, 100.0, "24h shipping", categoria1, publicador);
        producto2 = new Producto("Lamp", "Lamp description", now, now.plusDays(3),
                20.0, 25.0, "48h shipping", categoria2, publicador);
        producto3 = new Producto("Phone case", "Phone case description", now, now.plusDays(2),
                10.0, 10.0, "24h shipping", categoria1, publicador);
        producto4 = new Producto("Phone charger", "Phone charger description", now, now.plusDays(2),
                15.0, 15.0, "24h shipping", categoria1, publicador);
    }

    private void saveCategorias() {
        categoriaDao.save(categoria1);
        categoriaDao.save(categoria2);
    }

    private void saveProductos() {
        saveCategorias();
        userDao.save(publicador);
        productoDao.save(producto1);
        productoDao.save(producto2);
        productoDao.save(producto3);
        productoDao.save(producto4);
    }

    private List<Producto> allProductos() {
        return List.of(producto1, producto2, producto3, producto4);
    }

    @Test
    void testFindAllCategoriasReturnsCategorias() {
        saveCategorias();

        List<Categoria> result = catalogService.findAllCategorias();

        assertEquals(List.of(categoria1, categoria2), result);
    }

    @Test
    void testFindAllCategoriasRequestsSortByNameAscending() {
        categoriaDao.save(categoria2);
        categoriaDao.save(categoria1);

        List<Categoria> result = catalogService.findAllCategorias();

        assertEquals(List.of(categoria1, categoria2), result);
    }

    @Test
    void testFindAllCategoriasRequestsSortByName() {
        categoriaDao.save(new Categoria("Zeta"));
        categoriaDao.save(new Categoria("Alpha"));
        categoriaDao.save(new Categoria("Mid"));

        List<String> names = catalogService.findAllCategorias().stream()
                .map(Categoria::getName)
                .collect(Collectors.toList());

        assertEquals(List.of("Alpha", "Mid", "Zeta"), names);
    }

    @Test
    void testFindAllCategoriasReturnsEmptyList() {
        List<Categoria> result = catalogService.findAllCategorias();

        assertEquals(Collections.emptyList(), result);
    }

    @Test
    void testFindProductosReturnsProductosAndMoreItems() {
        saveProductos();

        Block<Producto> result = catalogService.findProductos(categoria1.getId(), "pho", 0, 2);

        assertEquals(new Block<>(List.of(producto1, producto3), true), result);
    }

    @Test
    void testFindProductosReturnsProductosAndNoMoreItems() {
        saveProductos();

        Block<Producto> result = catalogService.findProductos(categoria1.getId(), "pho", 1, 2);

        assertEquals(new Block<>(List.of(producto4), false), result);
    }

    @Test
    void testFindProductosReturnsEmptyBlock() {
        saveProductos();

        Block<Producto> result = catalogService.findProductos(NON_EXISTENT_ID, "nothing", 0, 10);

        assertEquals(new Block<>(List.of(), false), result);
    }

    @Test
    void testFindProductosKeepsOrder() {
        saveProductos();

        Block<Producto> result = catalogService.findProductos(null, null, 0, 5);

        assertEquals(List.of(producto2, producto1, producto3, producto4), result.getItems());
    }

    @ParameterizedTest
    @CsvSource(value = {
            "Electronics, phone, 0, 10",
            "NULL,        phone, 2, 5",
            "Home,        NULL,  1, 1",
            "NULL,        NULL,  0, 20",
            "Electronics, '',    0, 3"
    }, nullValues = "NULL")
    void testFindProductosDelegatesArguments(String categoriaName, String keywords, int page, int size) {
        saveProductos();
        Map<String, Categoria> categorias = Map.of("Electronics", categoria1, "Home", categoria2);
        Long categoriaId = categoriaName == null ? null : categorias.get(categoriaName).getId();

        Block<Producto> result = catalogService.findProductos(categoriaId, keywords, page, size);

        List<Producto> matching = allProductos().stream()
                .filter(p -> categoriaId == null || p.getCategoria().getId().equals(categoriaId))
                .filter(p -> keywords == null || keywords.isEmpty()
                        || p.getNombre().toLowerCase().contains(keywords.toLowerCase()))
                .sorted((a, b) -> a.getNombre().compareTo(b.getNombre()))
                .collect(Collectors.toList());
        int from = Math.min(page * size, matching.size());
        int to = Math.min(from + size, matching.size());

        assertEquals(new Block<>(matching.subList(from, to), to < matching.size()), result);
    }

    @Test
    void testFindProductosWithExistMoreItems() {
        saveProductos();

        Block<Producto> result = catalogService.findProductos(categoria1.getId(), "phone", 0, 1);

        assertEquals(true, result.getExistMoreItems());
    }

    @Test
    void testFindProductosWithoutExistMoreItems() {
        saveProductos();

        Block<Producto> result = catalogService.findProductos(categoria2.getId(), "lamp", 0, 1);

        assertEquals(false, result.getExistMoreItems());
    }

    @Test
    void testVerDetallesProductoWhenProductoExists() throws InstanceNotFoundException {
        saveProductos();

        Producto result = catalogService.verDetallesProducto(producto1.getId());

        assertSame(producto1, result);
    }

    @Test
    void testVerDetallesProductoDelegatesArgument() throws InstanceNotFoundException {
        saveProductos();

        Producto result = catalogService.verDetallesProducto(producto1.getId());

        assertEquals(producto1.getId(), result.getId());
    }

    @Test
    void testVerDetallesProductoWhenProductoDoesNotExist() {
        assertThrows(InstanceNotFoundException.class,
                () -> catalogService.verDetallesProducto(NON_EXISTENT_ID));
    }

}
