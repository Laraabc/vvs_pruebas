package model.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.SliceImpl;
import org.springframework.data.domain.Sort;

import es.udc.paproject.backend.model.entities.Categoria;
import es.udc.paproject.backend.model.entities.CategoriaDao;
import es.udc.paproject.backend.model.entities.Producto;
import es.udc.paproject.backend.model.entities.ProductoDao;
import es.udc.paproject.backend.model.entities.User;
import es.udc.paproject.backend.model.exceptions.InstanceNotFoundException;
import es.udc.paproject.backend.model.services.Block;
import es.udc.paproject.backend.model.services.CatalogServiceImpl;

@ExtendWith(MockitoExtension.class)
class CatalogServiceImplTest {

    @Mock
    private CategoriaDao categoriaDao;

    @Mock
    private ProductoDao productoDao;

    @InjectMocks
    private CatalogServiceImpl catalogService;

    private Categoria categoria1;
    private Categoria categoria2;
    private Producto producto1;
    private Producto producto2;

    @BeforeEach
    void setUp() {
        categoria1 = new Categoria("Electronics");
        categoria1.setId(1L);
        categoria2 = new Categoria("Home");
        categoria2.setId(2L);

        User publicador = new User();
        LocalDateTime now = LocalDateTime.now();

        producto1 = new Producto(10L, "Phone", "Phone description", now, now.plusDays(2),
                100.0, 100.0, "24h shipping", categoria1, publicador);
        producto2 = new Producto(11L, "Lamp", "Lamp description", now, now.plusDays(3),
                20.0, 25.0, "48h shipping", categoria2, publicador);
    }

    private static Slice<Producto> slice(List<Producto> content, int page, int size, boolean hasNext) {
        return new SliceImpl<>(content, PageRequest.of(page, size), hasNext);
    }

    private Sort captureSort() {
        when(categoriaDao.findAll(any(Sort.class))).thenReturn(List.of());

        catalogService.findAllCategorias();

        ArgumentCaptor<Sort> sortCaptor = ArgumentCaptor.forClass(Sort.class);
        verify(categoriaDao).findAll(sortCaptor.capture());
        return sortCaptor.getValue();
    }

    @Test
    void testFindAllCategoriasReturnsCategorias() {
        List<Categoria> categorias = List.of(categoria1, categoria2);
        when(categoriaDao.findAll(any(Sort.class))).thenReturn(categorias);

        List<Categoria> result = catalogService.findAllCategorias();

        assertSame(categorias, result);
    }

    @Test
    void testFindAllCategoriasRequestsSortByNameAscending() {
        Sort sort = captureSort();

        assertEquals(Sort.by(Sort.Direction.ASC, "name"), sort);
    }

    @Test
    void testFindAllCategoriasRequestsSortByName() {
        Sort sort = captureSort();

        assertNotNull(sort.getOrderFor("name"));
    }

    @Test
    void testFindAllCategoriasReturnsEmptyList() {
        when(categoriaDao.findAll(any(Sort.class))).thenReturn(Collections.emptyList());

        List<Categoria> result = catalogService.findAllCategorias();

        assertEquals(Collections.emptyList(), result);
    }

    @Test
    void testFindProductosReturnsProductosAndMoreItems() {
        List<Producto> productos = List.of(producto1, producto2);
        when(productoDao.find(1L, "pho", 0, 2)).thenReturn(slice(productos, 0, 2, true));

        Block<Producto> result = catalogService.findProductos(1L, "pho", 0, 2);

        assertEquals(new Block<>(productos, true), result);
    }

    @Test
    void testFindProductosReturnsProductosAndNoMoreItems() {
        List<Producto> productos = List.of(producto1);
        when(productoDao.find(1L, "pho", 1, 2)).thenReturn(slice(productos, 1, 2, false));

        Block<Producto> result = catalogService.findProductos(1L, "pho", 1, 2);

        assertEquals(new Block<>(productos, false), result);
    }

    @Test
    void testFindProductosReturnsEmptyBlock() {
        when(productoDao.find(99L, "nothing", 0, 10)).thenReturn(slice(List.of(), 0, 10, false));

        Block<Producto> result = catalogService.findProductos(99L, "nothing", 0, 10);

        assertEquals(new Block<>(List.of(), false), result);
    }

    @Test
    void testFindProductosKeepsOrder() {
        List<Producto> productos = List.of(producto2, producto1);
        when(productoDao.find(null, null, 0, 5)).thenReturn(slice(productos, 0, 5, false));

        Block<Producto> result = catalogService.findProductos(null, null, 0, 5);

        assertEquals(List.of(producto2, producto1), result.getItems());
    }

    @ParameterizedTest
    @CsvSource(value = {
            "1,    phone, 0, 10",
            "NULL, phone, 2, 5",
            "3,    NULL,  1, 1",
            "NULL, NULL,  0, 20",
            "4,    '',    0, 3"
    }, nullValues = "NULL")
    void testFindProductosDelegatesArguments(Long categoriaId, String keywords, int page, int size) {
        when(productoDao.find(categoriaId, keywords, page, size))
                .thenReturn(slice(List.of(producto1), page, size, false));

        catalogService.findProductos(categoriaId, keywords, page, size);

        verify(productoDao).find(categoriaId, keywords, page, size);
    }

    @Test
    void testFindProductosWithExistMoreItems() {
        when(productoDao.find(anyLong(), anyString(), anyInt(), anyInt()))
                .thenReturn(slice(List.of(producto1), 0, 1, true));

        Block<Producto> result = catalogService.findProductos(1L, "x", 0, 1);

        assertEquals(true, result.getExistMoreItems());
    }

    @Test
    void testFindProductosWithoutExistMoreItems() {
        when(productoDao.find(anyLong(), anyString(), anyInt(), anyInt()))
                .thenReturn(slice(List.of(producto1), 0, 1, false));

        Block<Producto> result = catalogService.findProductos(1L, "x", 0, 1);

        assertEquals(false, result.getExistMoreItems());
    }

    @Test
    void testVerDetallesProductoWhenProductoExists() throws InstanceNotFoundException {
        when(productoDao.findById(10L)).thenReturn(Optional.of(producto1));

        Producto result = catalogService.verDetallesProducto(10L);

        assertSame(producto1, result);
    }

    @Test
    void testVerDetallesProductoDelegatesArgument() throws InstanceNotFoundException {
        when(productoDao.findById(10L)).thenReturn(Optional.of(producto1));

        catalogService.verDetallesProducto(10L);

        verify(productoDao).findById(10L);
    }

    @Test
    void testVerDetallesProductoWhenProductoDoesNotExist() {
        when(productoDao.findById(999L)).thenReturn(Optional.empty());

        assertThrows(InstanceNotFoundException.class, () -> catalogService.verDetallesProducto(999L));
    }

}
