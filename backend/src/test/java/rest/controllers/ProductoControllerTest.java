package rest.controllers;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import es.udc.paproject.backend.model.entities.Producto;
import es.udc.paproject.backend.model.exceptions.InstanceNotFoundException;
import es.udc.paproject.backend.model.services.Block;
import es.udc.paproject.backend.model.services.ProductoService;
import es.udc.paproject.backend.rest.controllers.ProductoController;
import es.udc.paproject.backend.rest.dtos.AddProductParamsDto;
import es.udc.paproject.backend.rest.dtos.BlockDto;
import es.udc.paproject.backend.rest.dtos.VerProductoDto;

@ExtendWith(MockitoExtension.class)
class ProductoControllerTest {

    private static final Long USER_ID = 7L;
    private static final Long CATEGORY_ID = 3L;

    @Mock
    private ProductoService productoService;

    @InjectMocks
    private ProductoController productoController;

    private AddProductParamsDto params;

    private Producto createProduct(Long id, String name) {
        return new Producto(id, name, "Description", LocalDateTime.now(),
                LocalDateTime.now().plusHours(1), 10.0, 12.0, "Shipping", null, null);
    } 
    
    private AddProductParamsDto createProductDto() {
        params = new AddProductParamsDto();
        params.setNombre("Bicycle");
        params.setDescripcion("Mountain bicycle");
        params.setDuracionPuja(30);
        params.setPrecioSalida(125.50);
        params.setInformacionEnvio("International shipping");
        params.setCategoriaId(CATEGORY_ID);
        return params;
    }

    @Test
    void testInsertProduct() throws InstanceNotFoundException {
        Producto product = new Producto();
        product.setId(42L);
        when(productoService.insertarProducto("Bicycle", "Mountain bicycle", 30,
                125.50, "International shipping", CATEGORY_ID, USER_ID)).thenReturn(product);

        Long result = productoController.insertarProducto(USER_ID, createProductDto());

        assertEquals(42L, result);
    }

    @Test
    void testInsertProductWithNonExistentUser() throws InstanceNotFoundException {
        InstanceNotFoundException exception =
                new InstanceNotFoundException("project.entities.user", USER_ID);
        when(productoService.insertarProducto("Bicycle", "Mountain bicycle", 30,
                125.50, "International shipping", CATEGORY_ID, USER_ID)).thenThrow(exception);

        assertEquals(exception, assertThrows(InstanceNotFoundException.class,
                () -> productoController.insertarProducto(USER_ID, createProductDto())));
    }

    @Test
    void testViewProductsByUserWithNoProducts() throws InstanceNotFoundException {
        when(productoService.verProductosPorUsuario(USER_ID, 0, 2))
                .thenReturn(new Block<>(Collections.emptyList(), false));

        BlockDto<VerProductoDto> result = productoController.verProductosPorUsuario(USER_ID, 0);

        assertEquals(0, result.getItems().size());
    }

    @Test
    void testViewProductsByUserMapsProducts() throws InstanceNotFoundException {
        Producto product = createProduct(15L, "Book");
        when(productoService.verProductosPorUsuario(USER_ID, 1, 2))
                .thenReturn(new Block<>(List.of(product), true));

        BlockDto<VerProductoDto> result = productoController.verProductosPorUsuario(USER_ID, 1);

        assertEquals("Book", result.getItems().get(0).getNombre());
    }

    @Test
    void testViewProductsByUserIncludesPaginationFlag() throws InstanceNotFoundException {
        Producto product = createProduct(15L, "Book");
        when(productoService.verProductosPorUsuario(USER_ID, 1, 2))
                .thenReturn(new Block<>(List.of(product), true));

        BlockDto<VerProductoDto> result = productoController.verProductosPorUsuario(USER_ID, 1);

        assertEquals(true, result.getExistMoreItems());
    }

    @Test
    void testViewProductsByUserWithNonExistentUser() throws InstanceNotFoundException {
        InstanceNotFoundException exception =
                new InstanceNotFoundException("project.entities.user", USER_ID);
        when(productoService.verProductosPorUsuario(USER_ID, 0, 2)).thenThrow(exception);

        assertEquals(exception, assertThrows(InstanceNotFoundException.class,
                () -> productoController.verProductosPorUsuario(USER_ID, 0)));
    }

}
