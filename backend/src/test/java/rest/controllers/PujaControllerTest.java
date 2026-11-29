package rest.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.MessageSource;
import org.springframework.test.util.ReflectionTestUtils;

import es.udc.paproject.backend.model.entities.Categoria;
import es.udc.paproject.backend.model.entities.EstadosPuja;
import es.udc.paproject.backend.model.entities.Producto;
import es.udc.paproject.backend.model.entities.Puja;
import es.udc.paproject.backend.model.entities.User;
import es.udc.paproject.backend.model.exceptions.InstanceNotFoundException;
import es.udc.paproject.backend.model.exceptions.PujaFueraDePlazoException;
import es.udc.paproject.backend.model.exceptions.PujaUsuarioPublicadorException;
import es.udc.paproject.backend.model.exceptions.PujaValorNoValidoException;
import es.udc.paproject.backend.model.services.Block;
import es.udc.paproject.backend.model.services.ProductoService;
import es.udc.paproject.backend.model.services.PujaService;
import es.udc.paproject.backend.rest.common.ErrorsDto;
import es.udc.paproject.backend.rest.controllers.PujaController;
import es.udc.paproject.backend.rest.dtos.AddPujaParamsDto;
import es.udc.paproject.backend.rest.dtos.BlockDto;
import es.udc.paproject.backend.rest.dtos.PujaRealizadaDto;
import es.udc.paproject.backend.rest.dtos.VerPujaDto;
import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.constraints.DoubleRange;
import net.jqwik.api.constraints.LongRange;

@ExtendWith(MockitoExtension.class)
class PujaControllerTest {

    private static final Long USER_ID = 7L;
    private static final Long PRODUCTO_ID = 10L;
    private static final Long PUJA_ID = 1L;
    private static final Double VALOR = 150.0;
    private static final Locale LOCALE = Locale.ENGLISH;

    private static final String USUARIO_PUBLICADOR_KEY = "project.exceptions.PujaUsuarioPublicadorException";
    private static final String FUERA_DE_PLAZO_KEY = "project.exceptions.PujaFueraDePlazoException";
    private static final String VALOR_NO_VALIDO_KEY = "project.exceptions.PujaValorNoValidoException";

    private static final long MARGEN_SEGUNDOS = 30;

    @Mock
    private PujaService pujaService;

    @Mock
    private ProductoService productoService;

    @Mock
    private MessageSource messageSource;

    @InjectMocks
    private PujaController pujaController;

    private Producto createProducto(Long id, String nombre, Double valorActual, LocalDateTime fechaFinPuja) {
        User publicador = new User("seller", "password", "Seller", "User", "seller@example.com");
        return new Producto(id, nombre, "description", LocalDateTime.now().minusDays(1), fechaFinPuja,
                10.0, valorActual, "24h shipping", new Categoria("Electronics"), publicador);
    }

    private Producto createProductoQueTerminaEnMinutos(long minutos) {
        return createProducto(PRODUCTO_ID, "Phone", VALOR,
                LocalDateTime.now().plusMinutes(minutos).plusSeconds(MARGEN_SEGUNDOS));
    }

    private Puja createPujaGanadora(Producto producto) {
        User pujador = new User("bidder", "password", "Bidder", "User", "bidder@example.com");
        Puja puja = new Puja(PUJA_ID, pujador, producto, VALOR, LocalDateTime.now());
        producto.setPujaGanadora(puja);
        return puja;
    }

    private AddPujaParamsDto createParams() {
        return new AddPujaParamsDto(VALOR, PRODUCTO_ID);
    }

    private PujaRealizadaDto insertarPujaGanadora(Producto producto) throws InstanceNotFoundException, PujaUsuarioPublicadorException,
            PujaFueraDePlazoException, PujaValorNoValidoException {
        Puja puja = createPujaGanadora(producto);
        when(pujaService.insertarPuja(VALOR, PRODUCTO_ID, USER_ID)).thenReturn(puja);
        when(productoService.buscarProducto(PRODUCTO_ID)).thenReturn(producto);
        return pujaController.insertarPuja(USER_ID, createParams());
    }

    private BlockDto<VerPujaDto> verPujas(List<Puja> pujas, int page, boolean existMoreItems)
            throws InstanceNotFoundException {
        when(pujaService.getPujasByUser(USER_ID, page, 2)).thenReturn(new Block<>(pujas, existMoreItems));
        return pujaController.verPujasPorUsuario(USER_ID, page);
    }

    @Test
    void testInsertarPujaReturnsPujaId() throws InstanceNotFoundException, PujaUsuarioPublicadorException,
            PujaFueraDePlazoException, PujaValorNoValidoException {
        PujaRealizadaDto result = insertarPujaGanadora(createProductoQueTerminaEnMinutos(60));

        assertEquals(PUJA_ID, result.getPujaId());
    }

    @Test
    void testInsertarPujaReturnsEstadoGanando() throws InstanceNotFoundException, PujaUsuarioPublicadorException,
            PujaFueraDePlazoException, PujaValorNoValidoException {
        PujaRealizadaDto result = insertarPujaGanadora(createProductoQueTerminaEnMinutos(60));

        assertEquals(EstadosPuja.GANANDO, result.getEstadoPuja());
    }

    @Test
    void testInsertarPujaReturnsTiempoRestante() throws InstanceNotFoundException, PujaUsuarioPublicadorException,
            PujaFueraDePlazoException, PujaValorNoValidoException {
        PujaRealizadaDto result = insertarPujaGanadora(createProductoQueTerminaEnMinutos(60));

        assertEquals(60L, result.getTiempoRestante());
    }

    @Test
    void testInsertarPujaReturnsPrecioActual() throws InstanceNotFoundException, PujaUsuarioPublicadorException,
            PujaFueraDePlazoException, PujaValorNoValidoException {
        PujaRealizadaDto result = insertarPujaGanadora(createProductoQueTerminaEnMinutos(60));

        assertEquals(VALOR, result.getPrecioActual());
    }

    @Test
    void testInsertarPujaWhenOtraPujaVaGanandoReturnsEstadoPerdedora() throws InstanceNotFoundException, PujaUsuarioPublicadorException,
            PujaFueraDePlazoException, PujaValorNoValidoException {
        Producto producto = createProducto(PRODUCTO_ID, "Phone", VALOR + 0.5,
                LocalDateTime.now().plusMinutes(60).plusSeconds(MARGEN_SEGUNDOS));
        User otroPujador = new User("winner", "password", "Winner", "User", "winner@example.com");
        producto.setPujaGanadora(new Puja(1L, otroPujador, producto, 200.0, LocalDateTime.now()));
        User pujador = new User("bidder", "password", "Bidder", "User", "bidder@example.com");
        Puja pujaPerdedora = new Puja(2L, pujador, producto, VALOR, LocalDateTime.now());
        when(pujaService.insertarPuja(VALOR, PRODUCTO_ID, USER_ID)).thenReturn(pujaPerdedora);
        when(productoService.buscarProducto(PRODUCTO_ID)).thenReturn(producto);

        PujaRealizadaDto result = pujaController.insertarPuja(USER_ID, createParams());

        assertEquals(EstadosPuja.PERDEDORA, result.getEstadoPuja());
    }

    @Test
    void testInsertarPujaDelegatesArgumentsToPujaService() throws InstanceNotFoundException, PujaUsuarioPublicadorException,
            PujaFueraDePlazoException, PujaValorNoValidoException {
        insertarPujaGanadora(createProductoQueTerminaEnMinutos(60));

        verify(pujaService).insertarPuja(VALOR, PRODUCTO_ID, USER_ID);
    }

    @Test
    void testInsertarPujaBuscaProducto() throws InstanceNotFoundException, PujaUsuarioPublicadorException,
            PujaFueraDePlazoException, PujaValorNoValidoException {
        insertarPujaGanadora(createProductoQueTerminaEnMinutos(60));

        verify(productoService).buscarProducto(PRODUCTO_ID);
    }

    @Test
    void testInsertarPujaWithNonExistentProductoThrowsInstanceNotFound() throws InstanceNotFoundException, PujaUsuarioPublicadorException,
            PujaFueraDePlazoException, PujaValorNoValidoException {
        when(pujaService.insertarPuja(VALOR, PRODUCTO_ID, USER_ID))
                .thenThrow(new InstanceNotFoundException("project.entities.producto", PRODUCTO_ID));

        assertThrows(InstanceNotFoundException.class, () -> pujaController.insertarPuja(USER_ID, createParams()));
    }

    @Test
    void testInsertarPujaWithNonExistentUserThrowsInstanceNotFound() throws InstanceNotFoundException, PujaUsuarioPublicadorException,
            PujaFueraDePlazoException, PujaValorNoValidoException {
        when(pujaService.insertarPuja(VALOR, PRODUCTO_ID, USER_ID))
                .thenThrow(new InstanceNotFoundException("project.entities.user", USER_ID));

        assertThrows(InstanceNotFoundException.class, () -> pujaController.insertarPuja(USER_ID, createParams()));
    }

    @Test
    void testInsertarPujaByPublicadorThrowsPujaUsuarioPublicador() throws InstanceNotFoundException, PujaUsuarioPublicadorException,
            PujaFueraDePlazoException, PujaValorNoValidoException {
        when(pujaService.insertarPuja(VALOR, PRODUCTO_ID, USER_ID)).thenThrow(new PujaUsuarioPublicadorException());

        assertThrows(PujaUsuarioPublicadorException.class,
                () -> pujaController.insertarPuja(USER_ID, createParams()));
    }

    @Test
    void testInsertarPujaFueraDePlazoThrowsPujaFueraDePlazo() throws InstanceNotFoundException, PujaUsuarioPublicadorException,
            PujaFueraDePlazoException, PujaValorNoValidoException {
        when(pujaService.insertarPuja(VALOR, PRODUCTO_ID, USER_ID)).thenThrow(new PujaFueraDePlazoException());

        assertThrows(PujaFueraDePlazoException.class, () -> pujaController.insertarPuja(USER_ID, createParams()));
    }

    @Test
    void testInsertarPujaWithValorNoValidoThrowsPujaValorNoValido() throws InstanceNotFoundException, PujaUsuarioPublicadorException,
            PujaFueraDePlazoException, PujaValorNoValidoException {
        when(pujaService.insertarPuja(VALOR, PRODUCTO_ID, USER_ID))
                .thenThrow(new PujaValorNoValidoException(VALOR, PRODUCTO_ID, 200.0));

        assertThrows(PujaValorNoValidoException.class, () -> pujaController.insertarPuja(USER_ID, createParams()));
    }

    @Test
    void testInsertarPujaWhenBuscarProductoFailsThrowsInstanceNotFound() throws InstanceNotFoundException, PujaUsuarioPublicadorException,
            PujaFueraDePlazoException, PujaValorNoValidoException {
        Producto producto = createProductoQueTerminaEnMinutos(60);
        when(pujaService.insertarPuja(VALOR, PRODUCTO_ID, USER_ID)).thenReturn(createPujaGanadora(producto));
        when(productoService.buscarProducto(PRODUCTO_ID))
                .thenThrow(new InstanceNotFoundException("project.entities.producto", PRODUCTO_ID));

        assertThrows(InstanceNotFoundException.class, () -> pujaController.insertarPuja(USER_ID, createParams()));
    }

    @Test
    void testVerPujasPorUsuarioConvertsPujas() throws InstanceNotFoundException {
        Producto producto = createProductoQueTerminaEnMinutos(60);

        BlockDto<VerPujaDto> result = verPujas(List.of(createPujaGanadora(producto)), 0, false);

        assertEquals("Phone", result.getItems().get(0).getNombreProducto());
    }

    @Test
    void testVerPujasPorUsuarioRequestsPageSizeTwo() throws InstanceNotFoundException {
        verPujas(Collections.emptyList(), 3, false);

        verify(pujaService).getPujasByUser(USER_ID, 3, 2);
    }

    @Test
    void testVerPujasPorUsuarioWithNoPujas() throws InstanceNotFoundException {
        BlockDto<VerPujaDto> result = verPujas(Collections.emptyList(), 0, false);

        assertEquals(0, result.getItems().size());
    }

    @Test
    void testVerPujasPorUsuarioExistMoreItemsTrue() throws InstanceNotFoundException {
        BlockDto<VerPujaDto> result = verPujas(Collections.emptyList(), 0, true);

        assertEquals(true, result.getExistMoreItems());
    }

    @Test
    void testVerPujasPorUsuarioExistMoreItemsFalse() throws InstanceNotFoundException {
        BlockDto<VerPujaDto> result = verPujas(Collections.emptyList(), 0, false);

        assertEquals(false, result.getExistMoreItems());
    }

    @Test
    void testVerPujasPorUsuarioWithNonExistentUserThrowsInstanceNotFound() throws InstanceNotFoundException {
        when(pujaService.getPujasByUser(USER_ID, 0, 2))
                .thenThrow(new InstanceNotFoundException("project.entities.user", USER_ID));

        assertThrows(InstanceNotFoundException.class, () -> pujaController.verPujasPorUsuario(USER_ID, 0));
    }

    @Test
    void testHandlePujaUsuarioPublicadorExceptionReturnsMessage() {
        when(messageSource.getMessage(USUARIO_PUBLICADOR_KEY, null, USUARIO_PUBLICADOR_KEY, LOCALE))
                .thenReturn("publicador");

        ErrorsDto result = pujaController.handlePujaUsuarioPublicadorException(
                new PujaUsuarioPublicadorException(), LOCALE);

        assertEquals("publicador", result.getGlobalError());
    }

    @Test
    void testHandlePujaUsuarioPublicadorExceptionUsesItsMessageKey() {
        pujaController.handlePujaUsuarioPublicadorException(new PujaUsuarioPublicadorException(), LOCALE);

        verify(messageSource).getMessage(USUARIO_PUBLICADOR_KEY, null, USUARIO_PUBLICADOR_KEY, LOCALE);
    }

    @Test
    void testHandlePujaFueraDePlazoExceptionReturnsMessage() {
        when(messageSource.getMessage(FUERA_DE_PLAZO_KEY, null, FUERA_DE_PLAZO_KEY, LOCALE))
                .thenReturn("fuera de plazo");

        ErrorsDto result = pujaController.handlePujaFueraDePlazoException(new PujaFueraDePlazoException(), LOCALE);

        assertEquals("fuera de plazo", result.getGlobalError());
    }

    @Test
    void testHandlePujaFueraDePlazoExceptionUsesItsMessageKey() {
        pujaController.handlePujaFueraDePlazoException(new PujaFueraDePlazoException(), LOCALE);

        verify(messageSource).getMessage(FUERA_DE_PLAZO_KEY, null, FUERA_DE_PLAZO_KEY, LOCALE);
    }

    @Test
    void testHandlePujaValorNoValidoExceptionReturnsMessage() {
        PujaValorNoValidoException exception = new PujaValorNoValidoException(VALOR, PRODUCTO_ID, 200.0);
        when(messageSource.getMessage(VALOR_NO_VALIDO_KEY, new Object[] {PRODUCTO_ID, 200.0, VALOR},
                VALOR_NO_VALIDO_KEY, LOCALE)).thenReturn("valor no valido");

        ErrorsDto result = pujaController.handlePujaValorNoValidoException(exception, LOCALE);

        assertEquals("valor no valido", result.getGlobalError());
    }

    @Test
    void testHandlePujaValorNoValidoExceptionPassesArgumentsInMessageOrder() {
        PujaValorNoValidoException exception = new PujaValorNoValidoException(VALOR, PRODUCTO_ID, 200.0);

        pujaController.handlePujaValorNoValidoException(exception, LOCALE);

        verify(messageSource).getMessage(VALOR_NO_VALIDO_KEY, new Object[] {PRODUCTO_ID, 200.0, VALOR},
                VALOR_NO_VALIDO_KEY, LOCALE);
    }

    @Property(tries = 100)
    void propertyHandlePujaValorNoValidoExceptionPassesArgumentsInMessageOrder(
            @ForAll @DoubleRange(min = 0.01, max = 100000) double valorPuja,
            @ForAll @LongRange(min = 1) long productoId,
            @ForAll @DoubleRange(min = 0.01, max = 100000) double valorActual) {
        MessageSource propertyMessageSource = mock(MessageSource.class);
        PujaController controller = new PujaController();
        ReflectionTestUtils.setField(controller, "messageSource", propertyMessageSource);

        controller.handlePujaValorNoValidoException(
                new PujaValorNoValidoException(valorPuja, productoId, valorActual), LOCALE);

        verify(propertyMessageSource).getMessage(VALOR_NO_VALIDO_KEY,
                new Object[] {productoId, valorActual, valorPuja}, VALOR_NO_VALIDO_KEY, LOCALE);
    }

}
