package rest.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDateTime;
import java.util.Locale;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import es.udc.paproject.backend.Application;
import es.udc.paproject.backend.model.entities.Categoria;
import es.udc.paproject.backend.model.entities.CategoriaDao;
import es.udc.paproject.backend.model.entities.EstadosPuja;
import es.udc.paproject.backend.model.entities.Producto;
import es.udc.paproject.backend.model.entities.ProductoDao;
import es.udc.paproject.backend.model.entities.Puja;
import es.udc.paproject.backend.model.entities.PujaDao;
import es.udc.paproject.backend.model.entities.User;
import es.udc.paproject.backend.model.entities.UserDao;
import es.udc.paproject.backend.model.exceptions.InstanceNotFoundException;
import es.udc.paproject.backend.model.exceptions.PujaFueraDePlazoException;
import es.udc.paproject.backend.model.exceptions.PujaUsuarioPublicadorException;
import es.udc.paproject.backend.model.exceptions.PujaValorNoValidoException;
import es.udc.paproject.backend.rest.common.ErrorsDto;
import es.udc.paproject.backend.rest.controllers.PujaController;
import es.udc.paproject.backend.rest.dtos.AddPujaParamsDto;
import es.udc.paproject.backend.rest.dtos.BlockDto;
import es.udc.paproject.backend.rest.dtos.PujaRealizadaDto;
import es.udc.paproject.backend.rest.dtos.VerPujaDto;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@SpringBootTest(classes = Application.class)
@ActiveProfiles("test")
@Transactional
class PujaControllerIntegrationTest {

    private static final Long NON_EXISTENT_ID = Long.valueOf(-1);
    private static final Double VALOR = 150.0;
    private static final Locale LOCALE = Locale.ENGLISH;

    private static final String USUARIO_PUBLICADOR_KEY = "project.exceptions.PujaUsuarioPublicadorException";
    private static final String FUERA_DE_PLAZO_KEY = "project.exceptions.PujaFueraDePlazoException";
    private static final String VALOR_NO_VALIDO_KEY = "project.exceptions.PujaValorNoValidoException";

    private static final long MARGEN_SEGUNDOS = 30;

    @Autowired
    private PujaController pujaController;

    @Autowired
    private UserDao userDao;

    @Autowired
    private CategoriaDao categoriaDao;

    @Autowired
    private ProductoDao productoDao;

    @Autowired
    private PujaDao pujaDao;

    @PersistenceContext
    private EntityManager entityManager;

    private Categoria categoria;
    private User publicador;
    private User pujador;

    @BeforeEach
    void setUp() {
        categoria = categoriaDao.save(new Categoria("Electronics"));
        publicador = createUser("seller");
        pujador = createUser("bidder");
    }

    private User createUser(String userName) {
        User user = new User(userName, "password", userName, "User", userName + "@example.com");
        user.setRole(User.RoleType.USER);
        return userDao.save(user);
    }

    private Producto createProducto(String nombre, Double valorActual, LocalDateTime fechaFinPuja) {
        return productoDao.save(new Producto(nombre, "description", LocalDateTime.now().minusDays(1), fechaFinPuja,
                10.0, valorActual, "24h shipping", categoria, publicador));
    }

    private Producto createProductoQueTerminaEnMinutos(long minutos) {
        return createProducto("Phone", VALOR,
                LocalDateTime.now().plusMinutes(minutos).plusSeconds(MARGEN_SEGUNDOS));
    }

    private PujaRealizadaDto pujar(User user, Producto producto, Double valor) throws InstanceNotFoundException,
            PujaUsuarioPublicadorException, PujaFueraDePlazoException, PujaValorNoValidoException {
        return pujaController.insertarPuja(user.getId(), new AddPujaParamsDto(valor, producto.getId()));
    }

    private PujaRealizadaDto insertarPujaGanadora(Producto producto) throws InstanceNotFoundException,
            PujaUsuarioPublicadorException, PujaFueraDePlazoException, PujaValorNoValidoException {
        return pujar(pujador, producto, VALOR);
    }

    private Puja recargarPuja(Long pujaId) {
        entityManager.flush();
        entityManager.clear();
        return pujaDao.findById(pujaId).orElseThrow();
    }

    private void crearPujasDelPujador(int numPujas) throws InstanceNotFoundException,
            PujaUsuarioPublicadorException, PujaFueraDePlazoException, PujaValorNoValidoException {
        for (int i = 0; i < numPujas; i++) {
            insertarPujaGanadora(createProductoQueTerminaEnMinutos(60));
        }
    }

    @Test
    void testInsertarPujaReturnsPujaId() throws InstanceNotFoundException, PujaUsuarioPublicadorException,
            PujaFueraDePlazoException, PujaValorNoValidoException {
        Producto producto = createProductoQueTerminaEnMinutos(60);

        PujaRealizadaDto result = insertarPujaGanadora(producto);

        assertEquals(producto.getPujaGanadora().getId(), result.getPujaId());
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
    void testInsertarPujaWhenOtraPujaVaGanandoReturnsEstadoPerdedora() throws InstanceNotFoundException,
            PujaUsuarioPublicadorException, PujaFueraDePlazoException, PujaValorNoValidoException {
        Producto producto = createProducto("Phone", 100.0,
                LocalDateTime.now().plusMinutes(60).plusSeconds(MARGEN_SEGUNDOS));
        User otroPujador = createUser("winner");
        pujar(otroPujador, producto, 200.0);

        PujaRealizadaDto result = pujar(pujador, producto, VALOR);

        assertEquals(EstadosPuja.PERDEDORA, result.getEstadoPuja());
    }

    @Test
    void testInsertarPujaDelegatesValorToPujaService() throws InstanceNotFoundException,
            PujaUsuarioPublicadorException, PujaFueraDePlazoException, PujaValorNoValidoException {
        PujaRealizadaDto result = insertarPujaGanadora(createProductoQueTerminaEnMinutos(60));

        Puja puja = recargarPuja(result.getPujaId());

        assertEquals(VALOR, puja.getValor());
    }

    @Test
    void testInsertarPujaDelegatesProductoIdToPujaService() throws InstanceNotFoundException,
            PujaUsuarioPublicadorException, PujaFueraDePlazoException, PujaValorNoValidoException {
        Producto producto = createProductoQueTerminaEnMinutos(60);

        PujaRealizadaDto result = insertarPujaGanadora(producto);
        Puja puja = recargarPuja(result.getPujaId());

        assertEquals(producto.getId(), puja.getProducto().getId());
    }

    @Test
    void testInsertarPujaDelegatesUserIdToPujaService() throws InstanceNotFoundException,
            PujaUsuarioPublicadorException, PujaFueraDePlazoException, PujaValorNoValidoException {
        PujaRealizadaDto result = insertarPujaGanadora(createProductoQueTerminaEnMinutos(60));

        Puja puja = recargarPuja(result.getPujaId());

        assertEquals(pujador.getId(), puja.getUser().getId());
    }

    @Test
    void testInsertarPujaBuscaProducto() throws InstanceNotFoundException, PujaUsuarioPublicadorException,
            PujaFueraDePlazoException, PujaValorNoValidoException {
        Producto producto = createProducto("Phone", 100.0,
                LocalDateTime.now().plusMinutes(60).plusSeconds(MARGEN_SEGUNDOS));
        pujar(createUser("winner"), producto, VALOR);

        PujaRealizadaDto result = pujar(pujador, producto, 200.0);

        assertEquals(VALOR + 0.5, result.getPrecioActual());
    }

    @Test
    void testInsertarPujaWithNonExistentProductoThrowsInstanceNotFound() {
        assertThrows(InstanceNotFoundException.class,
                () -> pujaController.insertarPuja(pujador.getId(), new AddPujaParamsDto(VALOR, NON_EXISTENT_ID)));
    }

    @Test
    void testInsertarPujaWithNonExistentUserThrowsInstanceNotFound() {
        Producto producto = createProductoQueTerminaEnMinutos(60);

        assertThrows(InstanceNotFoundException.class,
                () -> pujaController.insertarPuja(NON_EXISTENT_ID, new AddPujaParamsDto(VALOR, producto.getId())));
    }

    @Test
    void testInsertarPujaByPublicadorThrowsPujaUsuarioPublicador() {
        Producto producto = createProductoQueTerminaEnMinutos(60);

        assertThrows(PujaUsuarioPublicadorException.class, () -> pujar(publicador, producto, VALOR));
    }

    @Test
    void testInsertarPujaFueraDePlazoThrowsPujaFueraDePlazo() {
        Producto producto = createProducto("Phone", VALOR,
                LocalDateTime.now().minusMinutes(10).minusSeconds(MARGEN_SEGUNDOS));

        assertThrows(PujaFueraDePlazoException.class, () -> pujar(pujador, producto, VALOR));
    }

    @Test
    void testInsertarPujaWithValorNoValidoThrowsPujaValorNoValido() {
        Producto producto = createProducto("Phone", 200.0,
                LocalDateTime.now().plusMinutes(60).plusSeconds(MARGEN_SEGUNDOS));

        assertThrows(PujaValorNoValidoException.class, () -> pujar(pujador, producto, VALOR));
    }

    @Test
    void testVerPujasPorUsuarioConvertsPujas() throws InstanceNotFoundException, PujaUsuarioPublicadorException,
            PujaFueraDePlazoException, PujaValorNoValidoException {
        insertarPujaGanadora(createProductoQueTerminaEnMinutos(60));

        BlockDto<VerPujaDto> result = pujaController.verPujasPorUsuario(pujador.getId(), 0);

        assertEquals("Phone", result.getItems().get(0).getNombreProducto());
    }

    @Test
    void testVerPujasPorUsuarioRequestsPageSizeTwo() throws InstanceNotFoundException,
            PujaUsuarioPublicadorException, PujaFueraDePlazoException, PujaValorNoValidoException {
        crearPujasDelPujador(3);

        BlockDto<VerPujaDto> result = pujaController.verPujasPorUsuario(pujador.getId(), 0);

        assertEquals(2, result.getItems().size());
    }

    @Test
    void testVerPujasPorUsuarioWithNoPujas() throws InstanceNotFoundException {
        BlockDto<VerPujaDto> result = pujaController.verPujasPorUsuario(pujador.getId(), 0);

        assertEquals(0, result.getItems().size());
    }

    @Test
    void testVerPujasPorUsuarioExistMoreItemsTrue() throws InstanceNotFoundException,
            PujaUsuarioPublicadorException, PujaFueraDePlazoException, PujaValorNoValidoException {
        crearPujasDelPujador(3);

        BlockDto<VerPujaDto> result = pujaController.verPujasPorUsuario(pujador.getId(), 0);

        assertEquals(true, result.getExistMoreItems());
    }

    @Test
    void testVerPujasPorUsuarioExistMoreItemsFalse() throws InstanceNotFoundException,
            PujaUsuarioPublicadorException, PujaFueraDePlazoException, PujaValorNoValidoException {
        crearPujasDelPujador(3);

        BlockDto<VerPujaDto> result = pujaController.verPujasPorUsuario(pujador.getId(), 1);

        assertEquals(false, result.getExistMoreItems());
    }

    @Test
    void testVerPujasPorUsuarioWithNonExistentUserThrowsInstanceNotFound() {
        assertThrows(InstanceNotFoundException.class, () -> pujaController.verPujasPorUsuario(NON_EXISTENT_ID, 0));
    }

    @Test
    void testHandlePujaUsuarioPublicadorExceptionReturnsMessage() {
        ErrorsDto result = pujaController.handlePujaUsuarioPublicadorException(
                new PujaUsuarioPublicadorException(), LOCALE);

        assertEquals("The user that realizes the bid cannot be the publisher", result.getGlobalError());
    }

    @Test
    void testHandlePujaUsuarioPublicadorExceptionUsesItsMessageKey() {
        ErrorsDto result = pujaController.handlePujaUsuarioPublicadorException(
                new PujaUsuarioPublicadorException(), LOCALE);

        assertNotEquals(USUARIO_PUBLICADOR_KEY, result.getGlobalError());
    }

    @Test
    void testHandlePujaFueraDePlazoExceptionReturnsMessage() {
        ErrorsDto result = pujaController.handlePujaFueraDePlazoException(new PujaFueraDePlazoException(), LOCALE);

        assertEquals("You cannot bid on this product because the deadline has passed", result.getGlobalError());
    }

    @Test
    void testHandlePujaFueraDePlazoExceptionUsesItsMessageKey() {
        ErrorsDto result = pujaController.handlePujaFueraDePlazoException(new PujaFueraDePlazoException(), LOCALE);

        assertNotEquals(FUERA_DE_PLAZO_KEY, result.getGlobalError());
    }

    @Test
    void testHandlePujaValorNoValidoExceptionReturnsMessage() {
        PujaValorNoValidoException exception = new PujaValorNoValidoException(VALOR, 10L, 200.0);

        ErrorsDto result = pujaController.handlePujaValorNoValidoException(exception, LOCALE);

        assertNotEquals(VALOR_NO_VALIDO_KEY, result.getGlobalError());
    }

    @Test
    void testHandlePujaValorNoValidoExceptionPassesArgumentsInMessageOrder() {
        PujaValorNoValidoException exception = new PujaValorNoValidoException(VALOR, 10L, 200.0);

        ErrorsDto result = pujaController.handlePujaValorNoValidoException(exception, LOCALE);

        assertEquals("The minimum bid for product '10' is '200' and you have indicated '150'",
                result.getGlobalError());
    }

}
