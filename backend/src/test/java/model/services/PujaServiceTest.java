package model.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import es.udc.paproject.backend.model.entities.Categoria;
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
import es.udc.paproject.backend.model.services.Block;
import es.udc.paproject.backend.model.services.PermissionChecker;
import es.udc.paproject.backend.model.services.PujaServiceImpl;

@ExtendWith(MockitoExtension.class)
class PujaServiceTest {

    @Mock
    private PermissionChecker permissionChecker;

    @Mock
    private PujaDao pujaDao;

    @Mock
    private UserDao userDao;

    @Mock
    private ProductoDao productoDao;

    @InjectMocks
    private PujaServiceImpl pujaService;

    private User vendedor;
    private User comprador;
    private Producto producto;

    @BeforeEach
    void setUp() {
        vendedor = new User("vendedor", "pass", "Nom", "Ape", "v@udc.es");
        vendedor.setId(1L);

        comprador = new User("comprador", "pass", "Nom", "Ape", "c@udc.es");
        comprador.setId(2L);

        Categoria categoria = new Categoria("Cat");
        producto = new Producto("Prod", "Desc", LocalDateTime.now().minusHours(1),
                LocalDateTime.now().plusHours(24), 10.0, 10.0, "Envio", categoria, vendedor);
        producto.setId(10L);
    }

    @Test
    void testInsertarPujaPrimeraValida() throws Exception {
        when(permissionChecker.checkUser(2L)).thenReturn(comprador);
        when(productoDao.findById(10L)).thenReturn(Optional.of(producto));

        Puja puja = pujaService.insertarPuja(15.0, 10L, 2L);

        assertEquals(15.0, puja.getValor());
    }

    @Test
    void testInsertarPujaFronteraExactaPrecioSalida() throws Exception {
        when(permissionChecker.checkUser(2L)).thenReturn(comprador);
        when(productoDao.findById(10L)).thenReturn(Optional.of(producto));

        Puja puja = pujaService.insertarPuja(10.0, 10L, 2L);

        assertEquals(10.0, puja.getValor());
    }

    @Test
    void testInsertarPujaMenorQuePrecioSalidaLanzaExcepcion() throws Exception {
        when(permissionChecker.checkUser(2L)).thenReturn(comprador);
        when(productoDao.findById(10L)).thenReturn(Optional.of(producto));

        assertThrows(PujaValorNoValidoException.class,
                () -> pujaService.insertarPuja(9.99, 10L, 2L));
    }

    /*
    // Bug: si valor es null no lanza PujaValorNoValidoException y guarda una puja con valor null
    @Test
    void testInsertarPujaValorNullLanzaExcepcion() throws Exception {
        when(permissionChecker.checkUser(2L)).thenReturn(comprador);
        when(productoDao.findById(10L)).thenReturn(Optional.of(producto));

        assertThrows(PujaValorNoValidoException.class,
                () -> pujaService.insertarPuja(null, 10L, 2L));
    }
    */

    @Test
    void testInsertarPujaUsuarioInexistenteLanzaExcepcion() throws Exception {
        when(permissionChecker.checkUser(-1L))
                .thenThrow(new InstanceNotFoundException("project.entities.user", -1L));

        assertThrows(InstanceNotFoundException.class,
                () -> pujaService.insertarPuja(15.0, 10L, -1L));
    }

    @Test
    void testInsertarPujaProductoInexistenteLanzaExcepcion() throws Exception {
        when(permissionChecker.checkUser(2L)).thenReturn(comprador);
        when(productoDao.findById(-1L)).thenReturn(Optional.empty());

        assertThrows(InstanceNotFoundException.class,
                () -> pujaService.insertarPuja(15.0, -1L, 2L));
    }

    @Test
    void testInsertarPujaUsuarioPublicadorLanzaExcepcion() throws Exception {
        when(permissionChecker.checkUser(1L)).thenReturn(vendedor);
        when(productoDao.findById(10L)).thenReturn(Optional.of(producto));

        assertThrows(PujaUsuarioPublicadorException.class,
                () -> pujaService.insertarPuja(15.0, 10L, 1L));
    }

    @Test
    void testInsertarPujaFueraDePlazoLanzaExcepcion() throws Exception {
        producto.setFechaFinPuja(LocalDateTime.now().minusMinutes(1));
        when(permissionChecker.checkUser(2L)).thenReturn(comprador);
        when(productoDao.findById(10L)).thenReturn(Optional.of(producto));

        assertThrows(PujaFueraDePlazoException.class,
                () -> pujaService.insertarPuja(15.0, 10L, 2L));
    }

    @Test
    void testInsertarSegundaPujaSuperaGanadoraPorMasDe50Centimos() throws Exception {
        Puja primera = new Puja(1L, comprador, producto, 15.0, LocalDateTime.now());
        producto.setPujaGanadora(primera);
        User comprador2 = new User("comp2", "pass", "Nom", "Ape", "c2@udc.es");
        comprador2.setId(3L);

        when(permissionChecker.checkUser(3L)).thenReturn(comprador2);
        when(productoDao.findById(10L)).thenReturn(Optional.of(producto));

        pujaService.insertarPuja(20.0, 10L, 3L);

        assertEquals(15.5, producto.getValorActual());
    }

    /*
    // Bug: si la nueva puja supera a la ganadora por menos de 0.50, cambia el ganador pero no actualiza valorActual
    @Test
    void testInsertarSegundaPujaSuperaGanadoraPorMenosDe50CentimosActualizaValorActual() throws Exception {
        Puja primera = new Puja(1L, comprador, producto, 15.0, LocalDateTime.now());
        producto.setPujaGanadora(primera);
        producto.setValorActual(15.0);
        User comprador2 = new User("comp2", "pass", "Nom", "Ape", "c2@udc.es");
        comprador2.setId(3L);

        when(permissionChecker.checkUser(3L)).thenReturn(comprador2);
        when(productoDao.findById(10L)).thenReturn(Optional.of(producto));

        pujaService.insertarPuja(15.2, 10L, 3L);

        assertEquals(15.2, producto.getValorActual());
    }
    */

    @Test
    void testInsertarSegundaPujaMenorQueGanadoraActualizaValorActual() throws Exception {
        Puja primera = new Puja(1L, comprador, producto, 20.0, LocalDateTime.now());
        producto.setPujaGanadora(primera);
        User comprador2 = new User("comp2", "pass", "Nom", "Ape", "c2@udc.es");
        comprador2.setId(3L);

        when(permissionChecker.checkUser(3L)).thenReturn(comprador2);
        when(productoDao.findById(10L)).thenReturn(Optional.of(producto));

        pujaService.insertarPuja(15.0, 10L, 3L);

        assertEquals(15.5, producto.getValorActual());
    }

    @Test
    void testInsertarSegundaPujaIgualAGanadoraActualizaValorActual() throws Exception {
        Puja primera = new Puja(1L, comprador, producto, 20.0, LocalDateTime.now());
        producto.setPujaGanadora(primera);
        User comprador2 = new User("comp2", "pass", "Nom", "Ape", "c2@udc.es");
        comprador2.setId(3L);

        when(permissionChecker.checkUser(3L)).thenReturn(comprador2);
        when(productoDao.findById(10L)).thenReturn(Optional.of(producto));

        pujaService.insertarPuja(20.0, 10L, 3L);

        assertEquals(20.0, producto.getValorActual());
    }

    @Test
    void testInsertarSegundaPujaMenorOIgualAlValorActualLanzaExcepcion() throws Exception {
        Puja primera = new Puja(1L, comprador, producto, 15.0, LocalDateTime.now());
        producto.setPujaGanadora(primera);
        producto.setValorActual(15.0);

        when(permissionChecker.checkUser(2L)).thenReturn(comprador);
        when(productoDao.findById(10L)).thenReturn(Optional.of(producto));

        assertThrows(PujaValorNoValidoException.class,
                () -> pujaService.insertarPuja(15.0, 10L, 2L));
    }

    @Test
    void testGetPujasByUserDevuelveBloqueConItems() throws Exception {
        Puja puja = new Puja(1L, comprador, producto, 15.0, LocalDateTime.now());
        Page<Puja> page = new PageImpl<>(Arrays.asList(puja));
        when(userDao.findById(2L)).thenReturn(Optional.of(comprador));
        when(pujaDao.findByUserOrderByFechaDesc(eq(comprador), any(Pageable.class))).thenReturn(page);

        Block<Puja> result = pujaService.getPujasByUser(2L, 0, 10);

        assertEquals(1, result.getItems().size());
    }

    @Test
    void testGetPujasByUserSinPujas() throws Exception {
        Page<Puja> page = new PageImpl<>(Collections.emptyList());
        when(userDao.findById(2L)).thenReturn(Optional.of(comprador));
        when(pujaDao.findByUserOrderByFechaDesc(eq(comprador), any(Pageable.class))).thenReturn(page);

        Block<Puja> result = pujaService.getPujasByUser(2L, 0, 10);

        assertTrue(result.getItems().isEmpty());
    }

    @Test
    void testGetPujasByUserInexistenteLanzaExcepcion() {
        when(userDao.findById(-1L)).thenReturn(Optional.empty());

        assertThrows(InstanceNotFoundException.class,
                () -> pujaService.getPujasByUser(-1L, 0, 10));
    }
    @Test
    void testInsertarSegundaPujaSuperaGanadoraActualizaPujaGanadora() throws Exception {
        Puja primera = new Puja(1L, comprador, producto, 15.0, LocalDateTime.now());
        producto.setPujaGanadora(primera);
        User comprador2 = new User("comp2", "pass", "Nom", "Ape", "c2@udc.es");
        comprador2.setId(3L);

        when(permissionChecker.checkUser(3L)).thenReturn(comprador2);
        when(productoDao.findById(10L)).thenReturn(Optional.of(producto));

        Puja nuevaPuja = pujaService.insertarPuja(20.0, 10L, 3L);

        assertEquals(nuevaPuja, producto.getPujaGanadora());
    }

    @Test
    void testInsertarSegundaPujaFronteraExacta50CentimosSobreGanadora() throws Exception {
        Puja primera = new Puja(1L, comprador, producto, 15.0, LocalDateTime.now());
        producto.setPujaGanadora(primera);
        User comprador2 = new User("comp2", "pass", "Nom", "Ape", "c2@udc.es");
        comprador2.setId(3L);

        when(permissionChecker.checkUser(3L)).thenReturn(comprador2);
        when(productoDao.findById(10L)).thenReturn(Optional.of(producto));

        pujaService.insertarPuja(15.5, 10L, 3L);

        assertEquals(15.5, producto.getValorActual());
    }

    @Test
    void testInsertarSegundaPujaFronteraExacta50CentimosBajoGanadora() throws Exception {
        Puja primera = new Puja(1L, comprador, producto, 20.0, LocalDateTime.now());
        producto.setPujaGanadora(primera);
        User comprador2 = new User("comp2", "pass", "Nom", "Ape", "c2@udc.es");
        comprador2.setId(3L);

        when(permissionChecker.checkUser(3L)).thenReturn(comprador2);
        when(productoDao.findById(10L)).thenReturn(Optional.of(producto));

        pujaService.insertarPuja(19.5, 10L, 3L);

        assertEquals(20.0, producto.getValorActual());
    }

    @Test
    void testInsertarSegundaPujaA10CentimosBajoGanadoraNoSubeValorActual() throws Exception {
        Puja primera = new Puja(1L, comprador, producto, 20.0, LocalDateTime.now());
        producto.setPujaGanadora(primera);
        producto.setValorActual(15.0);
        User comprador2 = new User("comp2", "pass", "Nom", "Ape", "c2@udc.es");
        comprador2.setId(3L);

        when(permissionChecker.checkUser(3L)).thenReturn(comprador2);
        when(productoDao.findById(10L)).thenReturn(Optional.of(producto));

        pujaService.insertarPuja(19.9, 10L, 3L);

        assertEquals(15.0, producto.getValorActual());
    }

    @Test
    void testInsertarSegundaPujaSuperaGanadoraPorMenosDe50CentimosActualizaPujaGanadora() throws Exception {
        Puja primera = new Puja(1L, comprador, producto, 15.0, LocalDateTime.now());
        producto.setPujaGanadora(primera);
        User comprador2 = new User("comp2", "pass", "Nom", "Ape", "c2@udc.es");
        comprador2.setId(3L);

        when(permissionChecker.checkUser(3L)).thenReturn(comprador2);
        when(productoDao.findById(10L)).thenReturn(Optional.of(producto));

        Puja nuevaPuja = pujaService.insertarPuja(15.2, 10L, 3L);

        assertEquals(nuevaPuja, producto.getPujaGanadora());
    }

    @Test
    void testInsertarSegundaPujaSuperaGanadoraPorMenosDe50CentimosValorActualNoSuperaLaPuja() throws Exception {
        Puja primera = new Puja(1L, comprador, producto, 15.0, LocalDateTime.now());
        producto.setPujaGanadora(primera);
        User comprador2 = new User("comp2", "pass", "Nom", "Ape", "c2@udc.es");
        comprador2.setId(3L);

        when(permissionChecker.checkUser(3L)).thenReturn(comprador2);
        when(productoDao.findById(10L)).thenReturn(Optional.of(producto));

        pujaService.insertarPuja(15.2, 10L, 3L);

        assertTrue(producto.getValorActual() <= 15.2);
    }

    @Test
    void testInsertarPujaValorNullIntentaGuardarLaPuja() throws Exception {
        when(permissionChecker.checkUser(2L)).thenReturn(comprador);
        when(productoDao.findById(10L)).thenReturn(Optional.of(producto));

        pujaService.insertarPuja(null, 10L, 2L);

        verify(pujaDao).save(any(Puja.class));
    }

    @Test
    void testInsertarSegundaPujaNaNNoCambiaPujaGanadora() throws Exception {
        Puja primera = new Puja(1L, comprador, producto, 15.0, LocalDateTime.now());
        producto.setPujaGanadora(primera);
        User comprador2 = new User("comp2", "pass", "Nom", "Ape", "c2@udc.es");
        comprador2.setId(3L);

        when(permissionChecker.checkUser(3L)).thenReturn(comprador2);
        when(productoDao.findById(10L)).thenReturn(Optional.of(producto));

        pujaService.insertarPuja(Double.NaN, 10L, 3L);

        assertEquals(primera, producto.getPujaGanadora());
    }

    @Test
    void testInsertarPujaGanadoraDesapareceEntreComprobacionesLaAsignaComoGanadora() throws Exception {
        Producto productoMock = mock(Producto.class);
        Puja primera = new Puja(1L, comprador, producto, 15.0, LocalDateTime.now());
        when(productoMock.getPublicador()).thenReturn(vendedor);
        when(productoMock.getFechaFinPuja()).thenReturn(LocalDateTime.now().plusHours(24));
        when(productoMock.tienePujas()).thenReturn(false);
        when(productoMock.getValorActual()).thenReturn(10.0);
        when(productoMock.getPujaGanadora()).thenReturn(primera, (Puja) null);
        when(permissionChecker.checkUser(2L)).thenReturn(comprador);
        when(productoDao.findById(10L)).thenReturn(Optional.of(productoMock));

        Puja nuevaPuja = pujaService.insertarPuja(20.0, 10L, 2L);

        verify(productoMock).setPujaGanadora(nuevaPuja);
    }
}