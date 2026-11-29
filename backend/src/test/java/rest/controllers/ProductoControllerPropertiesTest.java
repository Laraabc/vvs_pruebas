package rest.controllers;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.springframework.test.util.ReflectionTestUtils;

import es.udc.paproject.backend.model.exceptions.InstanceNotFoundException;
import es.udc.paproject.backend.model.services.Block;
import es.udc.paproject.backend.model.services.ProductoService;
import es.udc.paproject.backend.rest.controllers.ProductoController;
import net.jqwik.api.Arbitraries;
import net.jqwik.api.Arbitrary;
import net.jqwik.api.ForAll;
import net.jqwik.api.Provide;
import net.jqwik.api.Property;

class ProductoControllerPropertiesTest {

    private static final Long USER_ID = 7L;

    @Property
    void verProductosPorUsuarioPideLaPaginaAlServicioConTamanoDos(
            @ForAll("paginas") int page) throws InstanceNotFoundException {
        ProductoService productoService = mock(ProductoService.class);
        ProductoController productoController = new ProductoController();
        ReflectionTestUtils.setField(productoController, "productoService", productoService);
        when(productoService.verProductosPorUsuario(USER_ID, page, 2))
                .thenReturn(new Block<>(List.of(), false));

        productoController.verProductosPorUsuario(USER_ID, page);

        verify(productoService).verProductosPorUsuario(USER_ID, page, 2);
    }

    @Provide
    Arbitrary<Integer> paginas() {
        return Arbitraries.integers().between(0, 1000);
    }
}
