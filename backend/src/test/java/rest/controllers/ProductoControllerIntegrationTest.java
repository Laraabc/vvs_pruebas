package rest.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import es.udc.paproject.backend.Application;
import es.udc.paproject.backend.model.entities.Categoria;
import es.udc.paproject.backend.model.entities.CategoriaDao;
import es.udc.paproject.backend.model.entities.User;
import es.udc.paproject.backend.model.entities.UserDao;
import es.udc.paproject.backend.model.exceptions.InstanceNotFoundException;
import es.udc.paproject.backend.rest.controllers.ProductoController;
import es.udc.paproject.backend.rest.dtos.AddProductParamsDto;
import es.udc.paproject.backend.rest.dtos.BlockDto;
import es.udc.paproject.backend.rest.dtos.VerProductoDto;

@SpringBootTest(classes = Application.class)
@ActiveProfiles("test")
@Transactional
class ProductoControllerIntegrationTest {

    private static final Long NON_EXISTENT_ID = Long.valueOf(-1);

    @Autowired
    private ProductoController productoController;

    @Autowired
    private UserDao userDao;

    @Autowired
    private CategoriaDao categoriaDao;

    private User user;
    private Categoria categoria;

    private AddProductParamsDto createProductParams(String name, Long categoryId) {
        AddProductParamsDto params = new AddProductParamsDto();
        params.setNombre(name);
        params.setDescripcion("Product description");
        params.setDuracionPuja(30);
        params.setPrecioSalida(125.50);
        params.setInformacionEnvio("International shipping");
        params.setCategoriaId(categoryId);
        return params;
    }

    @BeforeEach
    void setUp() {
        user = new User("user", "password",
                "Alice", "Owner", "alice@example.com");
        user.setRole(User.RoleType.USER);
        userDao.save(user);

        categoria = new Categoria("Category");
        categoriaDao.save(categoria);
    }

    @Test
    void testInsertProduct() throws InstanceNotFoundException {
        productoController.insertarProducto(user.getId(),
                createProductParams("Bicycle", categoria.getId()));

        BlockDto<VerProductoDto> result = productoController.verProductosPorUsuario(user.getId(), 0);

        assertEquals("Bicycle", result.getItems().get(0).getNombre());
    }

    @Test
    void testInsertProductWithNonExistentUser() {
        assertThrows(InstanceNotFoundException.class,
                () -> productoController.insertarProducto(NON_EXISTENT_ID,
                        createProductParams("Bicycle", categoria.getId())));
    }

    @Test
    void testInsertProductWithNonExistentCategory() {
        assertThrows(InstanceNotFoundException.class,
                () -> productoController.insertarProducto(user.getId(),
                        createProductParams("Unknown category product", -1L)));
    }

    @Test
    void testViewProductsByUser() throws InstanceNotFoundException {
        productoController.insertarProducto(user.getId(),
                createProductParams("Product name", categoria.getId()));

        BlockDto<VerProductoDto> result =
                productoController.verProductosPorUsuario(user.getId(), 0);

        assertEquals("Product name", result.getItems().get(0).getNombre());
    }

    @Test
    void testViewProductsByUserPagination() throws InstanceNotFoundException {
        productoController.insertarProducto(user.getId(),
                createProductParams("Product 1", categoria.getId()));
        productoController.insertarProducto(user.getId(),
                createProductParams("Product 2", categoria.getId()));
        productoController.insertarProducto(user.getId(),
                createProductParams("Product 3", categoria.getId()));

        BlockDto<VerProductoDto> resultPage1 =
                productoController.verProductosPorUsuario(user.getId(), 0);

        assertEquals(2, resultPage1.getItems().size());
    }

    @Test
    void testViewProductsByUserIncludesPaginationFlagTrue() throws InstanceNotFoundException {
        productoController.insertarProducto(user.getId(),
                createProductParams("Product 1", categoria.getId()));
        productoController.insertarProducto(user.getId(),
                createProductParams("Product 2", categoria.getId()));
        productoController.insertarProducto(user.getId(),
                createProductParams("Product 3", categoria.getId()));

        BlockDto<VerProductoDto> resultPage1 =
                productoController.verProductosPorUsuario(user.getId(), 0);

        assertEquals(true, resultPage1.getExistMoreItems());
    }

    @Test
    void testViewProductsByUserIncludesPaginationFlagFalse() throws InstanceNotFoundException {
        productoController.insertarProducto(user.getId(),
                createProductParams("Product 1", categoria.getId()));
        productoController.insertarProducto(user.getId(),
                createProductParams("Product 2", categoria.getId()));
        productoController.insertarProducto(user.getId(),
                createProductParams("Product 3", categoria.getId()));

        BlockDto<VerProductoDto> resultPage2 =
                productoController.verProductosPorUsuario(user.getId(), 1);

        assertEquals(false, resultPage2.getExistMoreItems());
    }

    @Test 
    void testViewProductsByUserWithNoProducts() throws InstanceNotFoundException {
        BlockDto<VerProductoDto> result =
                productoController.verProductosPorUsuario(user.getId(), 0);

        assertEquals(0, result.getItems().size());
    }

    @Test
    void testViewProductsWithNonExistentUser() {
        assertThrows(InstanceNotFoundException.class,
                () -> productoController.verProductosPorUsuario(NON_EXISTENT_ID, 0));
    }
}
