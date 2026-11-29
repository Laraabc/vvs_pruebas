package model.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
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
import es.udc.paproject.backend.model.services.ProductoService;

@SpringBootTest(classes = Application.class)
@ActiveProfiles("test")
@Transactional
class ProductoServiceIntegrationTest {

    private static final Long NON_EXISTENT_ID = Long.valueOf(-1);

    @Autowired
    private ProductoService productoService;

    @Autowired
    private ProductoDao productoDao;

    @Autowired
    private UserDao userDao;

    @Autowired
    private CategoriaDao categoriaDao;

    private User user;
    private Categoria categoria;

    @BeforeEach
    void setUp() {
        String suffix = UUID.randomUUID().toString();
        user = createUser("seller" + suffix);
        categoria = new Categoria("Category" + suffix);
        categoriaDao.save(categoria);
    }

    private User createUser(String userName) {
        User newUser = new User(userName, "password", "Alice", "Owner", userName + "@example.com");
        newUser.setRole(User.RoleType.USER);
        userDao.save(newUser);
        return newUser;
    }

    private Producto insertProduct(String name, int duration) throws InstanceNotFoundException {
        return productoService.insertarProducto(name, "Product description", duration, 125.50,
                "International shipping", categoria.getId(), user.getId());
    }

    private List<Long> getIds(Block<Producto> block) {
        return block.getItems().stream().map(Producto::getId).toList();
    }

    @Test
    void testInsertProductPersistsName() throws InstanceNotFoundException {
        Producto producto = insertProduct("Laptop", 30);

        assertEquals("Laptop", productoDao.findById(producto.getId()).get().getNombre());
    }

    @Test
    void testInsertProductPersistsDescription() throws InstanceNotFoundException {
        Producto producto = insertProduct("Laptop", 30);

        assertEquals("Product description", productoDao.findById(producto.getId()).get().getDescripcion());
    }

    @Test
    void testInsertProductPersistsShippingInfo() throws InstanceNotFoundException {
        Producto producto = insertProduct("Laptop", 30);

        assertEquals("International shipping",
                productoDao.findById(producto.getId()).get().getInformacionEnvio());
    }

    @Test
    void testInsertProductPersistsStartingPrice() throws InstanceNotFoundException {
        Producto producto = insertProduct("Laptop", 30);

        assertEquals(125.50, productoDao.findById(producto.getId()).get().getPrecioSalida());
    }

    @Test
    void testInsertProductCurrentValueEqualsStartingPrice() throws InstanceNotFoundException {
        Producto producto = insertProduct("Laptop", 30);

        assertEquals(125.50, productoDao.findById(producto.getId()).get().getValorActual());
    }

    @Test
    void testInsertProductPersistsCategory() throws InstanceNotFoundException {
        Producto producto = insertProduct("Laptop", 30);

        assertEquals(categoria.getId(), productoDao.findById(producto.getId()).get().getCategoria().getId());
    }

    @Test
    void testInsertProductPersistsPublisher() throws InstanceNotFoundException {
        Producto producto = insertProduct("Laptop", 30);

        assertEquals(user.getId(), productoDao.findById(producto.getId()).get().getPublicador().getId());
    }

    @Test
    void testInsertProductEndDateMatchesDuration() throws InstanceNotFoundException {
        Producto producto = insertProduct("Laptop", 90);

        long minutes = Duration.between(producto.getFechaPublicacion(), producto.getFechaFinPuja()).toMinutes();

        assertTrue(minutes == 90 || minutes == 89);
    }

    @Test
    void testInsertProductWithNonExistentUser() {
        assertThrows(InstanceNotFoundException.class,
                () -> productoService.insertarProducto("Laptop", "Product description", 30, 125.50,
                        "International shipping", categoria.getId(), NON_EXISTENT_ID));
    }

    @Test
    void testInsertProductWithNonExistentUserDoesNotSave() throws InstanceNotFoundException {
        long productCount = productoDao.count();
        assertEquals(productCount, productCountAfterInsertWithMissingUser());
    }

    @Test
    void testInsertProductWithNonExistentCategory() {
        assertThrows(InstanceNotFoundException.class,
                () -> productoService.insertarProducto("Laptop", "Product description", 30, 125.50,
                        "International shipping", NON_EXISTENT_ID, user.getId()));
    }

    @Test
    void testInsertProductWithNonExistentCategoryDoesNotSave() throws InstanceNotFoundException {
        long productCount = productoDao.count();
        assertEquals(productCount, productCountAfterInsertWithMissingCategory());
    }

    @Test
    void testFindProduct() throws InstanceNotFoundException {
        Producto producto = insertProduct("Camera", 30);

        assertEquals(producto.getId(), productoService.buscarProducto(producto.getId()).getId());
    }

    @Test
    void testFindProductWithNonExistentId() {
        assertThrows(InstanceNotFoundException.class,
                () -> productoService.buscarProducto(NON_EXISTENT_ID));
    }

    @Test
    void testViewProductsByUserOrderedByEndDateDesc() throws InstanceNotFoundException {
        Producto shortest = insertProduct("Short", 10);
        Producto longest = insertProduct("Long", 300);
        Producto middle = insertProduct("Middle", 100);

        Block<Producto> result = productoService.verProductosPorUsuario(user.getId(), 0, 10);

        assertEquals(List.of(longest.getId(), middle.getId(), shortest.getId()), getIds(result));
    }

    @Test
    void testViewProductsByUserFirstPage() throws InstanceNotFoundException {
        Producto first = insertProduct("First", 300);
        Producto second = insertProduct("Second", 200);
        insertProduct("Third", 100);

        Block<Producto> result = productoService.verProductosPorUsuario(user.getId(), 0, 2);

        assertEquals(List.of(first.getId(), second.getId()), getIds(result));
    }

    @Test
    void testViewProductsByUserSecondPage() throws InstanceNotFoundException {
        insertProduct("First", 300);
        insertProduct("Second", 200);
        Producto third = insertProduct("Third", 100);

        Block<Producto> result = productoService.verProductosPorUsuario(user.getId(), 1, 2);

        assertEquals(List.of(third.getId()), getIds(result));
    }

    @Test
    void testViewProductsByUserPaginationFlagTrue() throws InstanceNotFoundException {
        insertProduct("First", 300);
        insertProduct("Second", 200);
        insertProduct("Third", 100);

        Block<Producto> result = productoService.verProductosPorUsuario(user.getId(), 0, 2);

        assertTrue(result.getExistMoreItems());
    }

    @Test
    void testViewProductsByUserPaginationFlagFalse() throws InstanceNotFoundException {
        insertProduct("First", 300);
        insertProduct("Second", 200);

        Block<Producto> result = productoService.verProductosPorUsuario(user.getId(), 0, 2);

        assertFalse(result.getExistMoreItems());
    }

    @Test
    void testViewProductsByUserOnlyReturnsOwnProducts() throws InstanceNotFoundException {
        User other = createUser("other");
        Producto own = insertProduct("Own", 60);
        productoService.insertarProducto("Other", "Product description", 60, 125.50,
                "International shipping", categoria.getId(), other.getId());

        Block<Producto> result = productoService.verProductosPorUsuario(user.getId(), 0, 10);

        assertEquals(List.of(own.getId()), getIds(result));
    }

    @Test
    void testViewProductsByUserWithNoProducts() throws InstanceNotFoundException {
        Block<Producto> result = productoService.verProductosPorUsuario(user.getId(), 0, 10);

        assertTrue(result.getItems().isEmpty());
    }

    @Test
    void testViewProductsByUserWithNonExistentUser() {
        assertThrows(InstanceNotFoundException.class,
                () -> productoService.verProductosPorUsuario(NON_EXISTENT_ID, 0, 10));
    }

    private long productCountAfterInsertWithMissingUser() throws InstanceNotFoundException {
        try {
            productoService.insertarProducto("Laptop", "Product description", 30, 125.50,
                    "International shipping", categoria.getId(), NON_EXISTENT_ID);
        } catch (InstanceNotFoundException expected) {
            return productoDao.count();
        }
        throw new AssertionError("Expected missing publisher to be rejected");
    }

    private long productCountAfterInsertWithMissingCategory() throws InstanceNotFoundException {
        try {
            productoService.insertarProducto("Laptop", "Product description", 30, 125.50,
                    "International shipping", NON_EXISTENT_ID, user.getId());
        } catch (InstanceNotFoundException expected) {
            return productoDao.count();
        }
        throw new AssertionError("Expected missing category to be rejected");
    }
}
