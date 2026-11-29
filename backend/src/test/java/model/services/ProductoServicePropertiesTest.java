package model.services;

import es.udc.paproject.backend.model.entities.Categoria;
import es.udc.paproject.backend.model.entities.CategoriaDao;
import es.udc.paproject.backend.model.entities.Producto;
import es.udc.paproject.backend.model.entities.ProductoDao;
import es.udc.paproject.backend.model.entities.User;
import es.udc.paproject.backend.model.entities.UserDao;
import es.udc.paproject.backend.model.exceptions.InstanceNotFoundException;
import es.udc.paproject.backend.model.services.Block;
import es.udc.paproject.backend.model.services.PermissionChecker;
import es.udc.paproject.backend.model.services.ProductoServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.SliceImpl;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductoServicePropertiesTest {

    private static final Long PRODUCT_ID = 42L;
    private static final Long USER_ID = 20L;
    private static final Long CATEGORY_ID = 10L;

    @Mock
    private PermissionChecker permissionChecker;
    @Mock
    private ProductoDao productoDao;
    @Mock
    private CategoriaDao categoriaDao;
    @Mock
    private UserDao userDao;
    @InjectMocks
    private ProductoServiceImpl service;

    private User user;
    private Categoria category;
    private Producto product;

    @BeforeEach
    void setUp() {
        user = new User("seller", "password", "Seller", "Name", "seller@example.com");
        category = new Categoria("Category");
        product = new Producto();
        product.setId(PRODUCT_ID);
    }

    @Test
    void buscarProductoReturnsFoundProduct() throws InstanceNotFoundException {
        when(productoDao.findById(PRODUCT_ID)).thenReturn(Optional.of(product));
        assertSame(product, service.buscarProducto(PRODUCT_ID));
    }

    @Test
    void buscarProductoReportsMissingProduct() {
        when(productoDao.findById(PRODUCT_ID)).thenReturn(Optional.empty());
        assertThrows(InstanceNotFoundException.class, () -> service.buscarProducto(PRODUCT_ID));
    }

    @Test
    void buscarProductoQueriesDao() throws InstanceNotFoundException {
        when(productoDao.findById(PRODUCT_ID)).thenReturn(Optional.of(product));
        service.buscarProducto(PRODUCT_ID);
        verify(productoDao).findById(PRODUCT_ID);
    }

    @Test
    void insertarProductoCreatesProductWithName() throws InstanceNotFoundException {
        configureInsert();
        assertEquals("Laptop", service.insertarProducto("Laptop", "Description", 30, 125.5,
                "Shipping", CATEGORY_ID, USER_ID).getNombre());
    }

    @Test
    void insertarProductoInitializesCurrentPriceFromStartingPrice() throws InstanceNotFoundException {
        configureInsert();
        assertEquals(125.5, service.insertarProducto("Laptop", "Description", 30, 125.5,
                "Shipping", CATEGORY_ID, USER_ID).getValorActual());
    }

    @Test
    void insertarProductoUsesResolvedCategory() throws InstanceNotFoundException {
        configureInsert();
        assertSame(category, service.insertarProducto("Laptop", "Description", 30, 125.5,
                "Shipping", CATEGORY_ID, USER_ID).getCategoria());
    }

    @Test
    void insertarProductoUsesResolvedPublisher() throws InstanceNotFoundException {
        configureInsert();
        assertSame(user, service.insertarProducto("Laptop", "Description", 30, 125.5,
                "Shipping", CATEGORY_ID, USER_ID).getPublicador());
    }

    @Test
    void insertarProductoRejectsMissingPublisher() throws InstanceNotFoundException {
        when(permissionChecker.checkUser(USER_ID))
                .thenThrow(new InstanceNotFoundException("project.entities.user", USER_ID));
        assertThrows(InstanceNotFoundException.class, () -> service.insertarProducto(
                "Laptop", "Description", 30, 125.5, "Shipping", CATEGORY_ID, USER_ID));
    }

    @Test
    void insertarProductoRejectsMissingCategory() throws InstanceNotFoundException {
        when(permissionChecker.checkUser(USER_ID)).thenReturn(user);
        when(categoriaDao.findById(CATEGORY_ID)).thenReturn(Optional.empty());
        assertThrows(InstanceNotFoundException.class, () -> service.insertarProducto(
                "Laptop", "Description", 30, 125.5, "Shipping", CATEGORY_ID, USER_ID));
    }

    @Test
    void insertarProductoSavesCreatedProduct() throws InstanceNotFoundException {
        configureInsert();
        service.insertarProducto("Laptop", "Description", 30, 125.5,
                "Shipping", CATEGORY_ID, USER_ID);
        verify(productoDao).save(org.mockito.ArgumentMatchers.any(Producto.class));
    }

    @Test
    void verProductosPorUsuarioReturnsProductsFromRequestedPage() throws InstanceNotFoundException {
        Producto secondProduct = new Producto();
        when(userDao.findById(USER_ID)).thenReturn(Optional.of(user));
        when(productoDao.findByPublicadorOrderByFechaFinPujaDesc(user, PageRequest.of(1, 2)))
                .thenReturn(new SliceImpl<>(List.of(product, secondProduct)));
        Block<Producto> result = service.verProductosPorUsuario(USER_ID, 1, 2);
        assertEquals(List.of(product, secondProduct), result.getItems());
    }

    @Test
    void verProductosPorUsuarioCopiesHasNextTrue() throws InstanceNotFoundException {
        when(userDao.findById(USER_ID)).thenReturn(Optional.of(user));
        when(productoDao.findByPublicadorOrderByFechaFinPujaDesc(user, PageRequest.of(0, 1)))
                .thenReturn(new SliceImpl<>(List.of(product), PageRequest.of(0, 1), true));
        assertTrue(service.verProductosPorUsuario(USER_ID, 0, 1).getExistMoreItems());
    }

    @Test
    void verProductosPorUsuarioCopiesHasNextFalse() throws InstanceNotFoundException {
        when(userDao.findById(USER_ID)).thenReturn(Optional.of(user));
        when(productoDao.findByPublicadorOrderByFechaFinPujaDesc(user, PageRequest.of(0, 1)))
                .thenReturn(new SliceImpl<>(List.of(product), PageRequest.of(0, 1), false));
        assertFalse(service.verProductosPorUsuario(USER_ID, 0, 1).getExistMoreItems());
    }

    @Test
    void verProductosPorUsuarioRequestsPageAndSize() throws InstanceNotFoundException {
        when(userDao.findById(USER_ID)).thenReturn(Optional.of(user));
        when(productoDao.findByPublicadorOrderByFechaFinPujaDesc(user, PageRequest.of(2, 5)))
                .thenReturn(new SliceImpl<>(List.of()));
        service.verProductosPorUsuario(USER_ID, 2, 5);
        verify(productoDao).findByPublicadorOrderByFechaFinPujaDesc(user, PageRequest.of(2, 5));
    }

    @Test
    void verProductosPorUsuarioRejectsMissingUser() {
        when(userDao.findById(USER_ID)).thenReturn(Optional.empty());
        assertThrows(InstanceNotFoundException.class, () -> service.verProductosPorUsuario(USER_ID, 0, 5));
    }

    @Test
    void insertarProductoSetsPublicationDate() throws InstanceNotFoundException {
        configureInsert();
        LocalDateTime before = LocalDateTime.now().withNano(0);
        Producto result = service.insertarProducto("Laptop", "Description", 30, 125.5,
                "Shipping", CATEGORY_ID, USER_ID);
        assertTrue(!result.getFechaPublicacion().isBefore(before));
    }

    private void configureInsert() throws InstanceNotFoundException {
        when(permissionChecker.checkUser(USER_ID)).thenReturn(user);
        when(categoriaDao.findById(CATEGORY_ID)).thenReturn(Optional.of(category));
    }
}
