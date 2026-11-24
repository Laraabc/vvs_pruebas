package rest.dtos;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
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
import es.udc.paproject.backend.model.entities.Puja;
import es.udc.paproject.backend.model.entities.PujaDao;
import es.udc.paproject.backend.model.entities.User;
import es.udc.paproject.backend.model.entities.UserDao;
import es.udc.paproject.backend.rest.dtos.VerProductoDto;
import es.udc.paproject.backend.rest.dtos.verProductosConversor;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@SpringBootTest(classes = Application.class)
@ActiveProfiles("test")
@Transactional
class VerProductosConversorIntegrationTest {

    private static final long MARGEN_SEGUNDOS = 30;

    @Autowired
    private ProductoDao productoDao;

    @Autowired
    private CategoriaDao categoriaDao;

    @Autowired
    private UserDao userDao;

    @Autowired
    private PujaDao pujaDao;

    @PersistenceContext
    private EntityManager entityManager;

    private Categoria categoria;
    private User publicador;

    @BeforeEach
    void setUp() {
        categoria = categoriaDao.save(new Categoria("Electronics"));

        publicador = new User("seller", "password", "Seller", "User", "seller@example.com");
        publicador.setRole(User.RoleType.USER);
        userDao.save(publicador);
    }

    private Producto createProducto(String nombre, Double valorActual, LocalDateTime fechaFinPuja) {
        LocalDateTime now = LocalDateTime.now();
        return productoDao.save(new Producto(nombre, "description", now.minusDays(1), fechaFinPuja,
                10.0, valorActual, "24h shipping", categoria, publicador));
    }

    private Producto createProductoQueTerminaEnMinutos(long minutos) {
        LocalDateTime fechaFin = LocalDateTime.now().plusMinutes(minutos).plusSeconds(MARGEN_SEGUNDOS);
        return createProducto("Phone", 100.0, fechaFin);
    }

    private Producto createProductoTerminadoHaceMinutos(long minutos) {
        LocalDateTime fechaFin = LocalDateTime.now().minusMinutes(minutos).minusSeconds(MARGEN_SEGUNDOS);
        return createProducto("Phone", 100.0, fechaFin);
    }

    private Producto createProductoConPujaGanadora(String emailGanador) {
        Producto producto = createProductoQueTerminaEnMinutos(60);
        User ganador = new User("winner", "password", "Winner", "User", emailGanador);
        ganador.setRole(User.RoleType.USER);
        userDao.save(ganador);
        Puja puja = pujaDao.save(new Puja(ganador, producto, 150.0));
        producto.setPujaGanadora(puja);
        return productoDao.save(producto);
    }

    private List<Producto> recargar(List<Producto> productos) {
        entityManager.flush();
        entityManager.clear();
        return productos.stream()
                .map(p -> productoDao.findById(p.getId()).orElseThrow())
                .toList();
    }

    private VerProductoDto convertirUno(Producto producto) {
        return verProductosConversor.toVerProductoDtos(recargar(List.of(producto))).get(0);
    }

    @Test
    void testToVerProductoDtosWithEmptyList() {
        List<VerProductoDto> result = verProductosConversor.toVerProductoDtos(recargar(List.of()));

        assertTrue(result.isEmpty());
    }

    @Test
    void testToVerProductoDtosReturnsOneDtoPerProducto() {
        List<Producto> productos = List.of(createProductoQueTerminaEnMinutos(10),
                createProductoQueTerminaEnMinutos(20), createProductoQueTerminaEnMinutos(30));

        List<VerProductoDto> result = verProductosConversor.toVerProductoDtos(recargar(productos));

        assertEquals(3, result.size());
    }

    @Test
    void testToVerProductoDtosKeepsOrder() {
        LocalDateTime fechaFin = LocalDateTime.now().plusDays(1);
        List<Producto> productos = List.of(createProducto("Lamp", 20.0, fechaFin),
                createProducto("Phone", 100.0, fechaFin));

        List<VerProductoDto> result = verProductosConversor.toVerProductoDtos(recargar(productos));

        assertEquals(List.of("Lamp", "Phone"), result.stream().map(VerProductoDto::getNombre).toList());
    }

    @Test
    void testToVerProductoDtosCopiesNombre() {
        VerProductoDto result = convertirUno(createProductoQueTerminaEnMinutos(60));

        assertEquals("Phone", result.getNombre());
    }

    @Test
    void testToVerProductoDtosCopiesValorActual() {
        VerProductoDto result = convertirUno(createProductoQueTerminaEnMinutos(60));

        assertEquals(100.0, result.getPrecioActual());
    }

    @Test
    void testToVerProductoDtosBuildsEnlace() {
        Producto producto = createProductoQueTerminaEnMinutos(60);

        VerProductoDto result = convertirUno(producto);

        assertEquals("/catalog/productos/" + producto.getId(), result.getEnlace());
    }

    @Test
    void testToVerProductoDtosCalculatesMinutosRestantes() {
        VerProductoDto result = convertirUno(createProductoQueTerminaEnMinutos(60));

        assertEquals(60, result.getMinutosRestantesPuja());
    }

    @Test
    void testToVerProductoDtosWithPujaEnCursoIsNotFinalizada() {
        VerProductoDto result = convertirUno(createProductoQueTerminaEnMinutos(60));

        assertFalse(result.isFinalizada());
    }

    @Test
    void testToVerProductoDtosWithOneMinuteLeftIsNotFinalizada() {
        VerProductoDto result = convertirUno(createProductoQueTerminaEnMinutos(1));

        assertFalse(result.isFinalizada());
    }

    @Test
    void testToVerProductoDtosWithZeroMinutesLeftHasZeroMinutos() {
        VerProductoDto result = convertirUno(createProductoQueTerminaEnMinutos(0));

        assertEquals(0, result.getMinutosRestantesPuja());
    }

    @Test
    void testToVerProductoDtosWithZeroMinutesLeftIsFinalizada() {
        VerProductoDto result = convertirUno(createProductoQueTerminaEnMinutos(0));

        assertTrue(result.isFinalizada());
    }

    /*@Test
    void testToVerProductoDtosWithPujaTerminadaDoesNotHaveNegativeMinutos() {
        VerProductoDto result = convertirUno(createProductoTerminadoHaceMinutos(10));

        assertEquals(0, result.getMinutosRestantesPuja());
    }*/

    @Test
    void testToVerProductoDtosWithPujaTerminadaIsFinalizada() {
        VerProductoDto result = convertirUno(createProductoTerminadoHaceMinutos(10));

        assertTrue(result.isFinalizada());
    }

    @Test
    void testToVerProductoDtosWithoutPujaGanadoraHasNullCorreoGanador() {
        VerProductoDto result = convertirUno(createProductoQueTerminaEnMinutos(60));

        assertNull(result.getCorreoGanador());
    }

    @Test
    void testToVerProductoDtosWithPujaGanadoraHasCorreoGanador() {
        VerProductoDto result = convertirUno(createProductoConPujaGanadora("winner@example.com"));

        assertEquals("winner@example.com", result.getCorreoGanador());
    }

}
