package rest.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import es.udc.paproject.backend.model.entities.Categoria;
import es.udc.paproject.backend.model.entities.Producto;
import es.udc.paproject.backend.model.entities.User;
import es.udc.paproject.backend.model.exceptions.InstanceNotFoundException;
import es.udc.paproject.backend.model.services.Block;
import es.udc.paproject.backend.model.services.CatalogService;
import es.udc.paproject.backend.rest.controllers.CatalogController;
import es.udc.paproject.backend.rest.dtos.BlockDto;
import es.udc.paproject.backend.rest.dtos.CategoriaDto;
import es.udc.paproject.backend.rest.dtos.DetallesProductoDto;
import es.udc.paproject.backend.rest.dtos.ResumenProductoDto;

@ExtendWith(MockitoExtension.class)
class CatalogControllerTest {

    @Mock
    private CatalogService catalogService;

    @InjectMocks
    private CatalogController catalogController;

    private Producto crearProducto(Long id, String nombre) {
        User vendedor = new User("vendedor", "pass", "Nom", "Ape", "v@udc.es");
        vendedor.setId(1L);
        Categoria cat = new Categoria("Electrónica");
        cat.setId(2L);
        LocalDateTime ahora = LocalDateTime.now();
        Producto p = new Producto(nombre, "Desc", ahora.minusHours(1), ahora.plusHours(5),
                10.0, 10.0, "Envio", cat, vendedor);
        p.setId(id);
        return p;
    }

    @Test
    void testFindAllCategoriasDevuelveListaDtos() {
        Categoria c1 = new Categoria("Portátiles");
        c1.setId(1L);
        Categoria c2 = new Categoria("Móviles");
        c2.setId(2L);
        when(catalogService.findAllCategorias()).thenReturn(Arrays.asList(c1, c2));

        List<CategoriaDto> result = catalogController.findAllCategorias();

        assertEquals(2, result.size());
    }

    @Test
    void testFindAllCategoriasVacia() {
        when(catalogService.findAllCategorias()).thenReturn(Collections.emptyList());

        List<CategoriaDto> result = catalogController.findAllCategorias();

        assertTrue(result.isEmpty());
    }

    @Test
    void testFindAllProductosConKeywordsHaceTrim() {
        Producto p = crearProducto(10L, "Ratón");
        when(catalogService.findProductos(2L, "ratón", 0, 2))
                .thenReturn(new Block<>(Arrays.asList(p), false));

        BlockDto<ResumenProductoDto> result = catalogController.findAllProductos(2L, "  ratón  ", 0);

        assertEquals("Ratón", result.getItems().get(0).getNombre());
    }

    @Test
    void testFindAllProductosConKeywordsNull() {
        when(catalogService.findProductos(null, null, 0, 2))
                .thenReturn(new Block<>(Collections.emptyList(), false));

        BlockDto<ResumenProductoDto> result = catalogController.findAllProductos(null, null, 0);

        assertFalse(result.getExistMoreItems());
    }

    @Test
    void testFindAllProductosConExistMoreItemsTrue() {
        Producto p1 = crearProducto(10L, "Prod 1");
        Producto p2 = crearProducto(11L, "Prod 2");
        when(catalogService.findProductos(null, null, 0, 2))
                .thenReturn(new Block<>(Arrays.asList(p1, p2), true));

        BlockDto<ResumenProductoDto> result = catalogController.findAllProductos(null, null, 0);

        assertTrue(result.getExistMoreItems());
    }

    @Test
    void testVerDetallesProductoExistente() throws InstanceNotFoundException {
        Producto p = crearProducto(10L, "Monitor");
        when(catalogService.verDetallesProducto(10L)).thenReturn(p);

        DetallesProductoDto dto = catalogController.verDetallesProducto(10L);

        assertEquals("Monitor", dto.getNombre());
    }

    @Test
    void testVerDetallesProductoInexistenteLanzaExcepcion() throws InstanceNotFoundException {
        when(catalogService.verDetallesProducto(-1L))
                .thenThrow(new InstanceNotFoundException("project.entities.producto", -1L));

        assertThrows(InstanceNotFoundException.class,
                () -> catalogController.verDetallesProducto(-1L));
    }
}