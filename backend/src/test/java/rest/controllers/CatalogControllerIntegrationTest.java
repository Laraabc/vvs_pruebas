package rest.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.util.List;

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
import es.udc.paproject.backend.rest.controllers.CatalogController;
import es.udc.paproject.backend.rest.dtos.BlockDto;
import es.udc.paproject.backend.rest.dtos.CategoriaDto;
import es.udc.paproject.backend.rest.dtos.DetallesProductoDto;
import es.udc.paproject.backend.rest.dtos.ResumenProductoDto;
import es.udc.paproject.backend.rest.dtos.CategoriaConversor;

@SpringBootTest(classes = Application.class)
@ActiveProfiles("test")
@Transactional
class CatalogControllerIntegrationTest {

    private static final Long NON_EXISTENT_ID = -1L;

    @Autowired
    private CatalogController catalogController;

    @Autowired
    private UserDao userDao;

    @Autowired
    private CategoriaDao categoriaDao;

    @Autowired
    private ProductoDao productoDao;

    private User vendedor;
    private Categoria catPortatiles;
    private Categoria catMonitores;

    private Producto crearProductoEnBd(String nombre, Categoria categoria) {
        LocalDateTime ahora = LocalDateTime.now();
        Producto p = new Producto(nombre, "Descripción de " + nombre,
                ahora.minusHours(1), ahora.plusHours(24),
                50.0, 50.0, "Envío gratis", categoria, vendedor);
        productoDao.save(p);
        return p;
    }

    @BeforeEach
    void setUp() {
        vendedor = new User("vendedorCat", "password", "Vendedor", "Test", "vendedor@example.com");
        vendedor.setRole(User.RoleType.USER);
        userDao.save(vendedor);

        catPortatiles = new Categoria("Portátiles");
        categoriaDao.save(catPortatiles);

        catMonitores = new Categoria("Monitores");
        categoriaDao.save(catMonitores);
    }

    @Test
    void testFindAllCategoriasDevuelveCategoriasGuardadas() {
        List<CategoriaDto> categorias = catalogController.findAllCategorias();

        assertEquals(2, categorias.size());
    }

    @Test
    void testFindAllProductosSinFiltros() {
        crearProductoEnBd("MacBook Pro", catPortatiles);

        BlockDto<ResumenProductoDto> result = catalogController.findAllProductos(null, null, 0);

        assertFalse(result.getItems().isEmpty());
    }

    @Test
    void testFindAllProductosFiltraPorCategoriaYKeywordsConEspacios() {
        crearProductoEnBd("Dell XPS 13", catPortatiles);
        crearProductoEnBd("Monitor Dell 27", catMonitores);

        BlockDto<ResumenProductoDto> result =
                catalogController.findAllProductos(catPortatiles.getId(), "  Dell  ", 0);

        assertEquals("Dell XPS 13", result.getItems().get(0).getNombre());
    }

    @Test
    void testFindAllProductosPaginacionExistMoreItemsTrue() {
        crearProductoEnBd("Producto 1", catPortatiles);
        crearProductoEnBd("Producto 2", catPortatiles);
        crearProductoEnBd("Producto 3", catPortatiles);

        BlockDto<ResumenProductoDto> result =
                catalogController.findAllProductos(catPortatiles.getId(), null, 0);

        assertTrue(result.getExistMoreItems());
    }

    @Test
    void testVerDetallesProductoExistente() throws InstanceNotFoundException {
        Producto guardado = crearProductoEnBd("ThinkPad X1", catPortatiles);

        DetallesProductoDto detalles = catalogController.verDetallesProducto(guardado.getId());

        assertEquals("ThinkPad X1", detalles.getNombre());
    }

    @Test
    void testVerDetallesProductoInexistenteLanzaExcepcion() {
        assertThrows(InstanceNotFoundException.class,
                () -> catalogController.verDetallesProducto(NON_EXISTENT_ID));
    }

    @Test
    void testFindAllCategoriasTrasAnadirOtraActualizaTotal() {
        categoriaDao.save(new Categoria("Teclados"));

        List<CategoriaDto> categorias = catalogController.findAllCategorias();

        assertEquals(3, categorias.size());
    }

    @Test
    void testCategoriaConversorEnIntegracion() {
        CategoriaDto dto = CategoriaConversor.toCategoriaDto(catPortatiles);

        assertEquals("Portátiles", dto.getNombre());
    }

    @Test
    void testCategoriaConversorToCategoriaDtoIdEnIntegracion() {
        CategoriaDto dto = CategoriaConversor.toCategoriaDto(catMonitores);

        assertEquals(catMonitores.getId(), dto.getId());
    }

    @Test
    void testCategoriaConversorToCategoriaDtosConElementosEnIntegracion() {
        List<CategoriaDto> dtos = CategoriaConversor.toCategoriaDtos(List.of(catPortatiles, catMonitores));

        assertEquals(2, dtos.size());
    }

    @Test
    void testCategoriaConversorToCategoriaDtosVacioEnIntegracion() {
        List<CategoriaDto> dtos = CategoriaConversor.toCategoriaDtos(List.of());

        assertTrue(dtos.isEmpty());
    }
}