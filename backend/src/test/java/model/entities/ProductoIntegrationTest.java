package model.entities;

import es.udc.paproject.backend.Application;
import es.udc.paproject.backend.model.entities.Categoria;
import es.udc.paproject.backend.model.entities.CategoriaDao;
import es.udc.paproject.backend.model.entities.Producto;
import es.udc.paproject.backend.model.entities.ProductoDao;
import es.udc.paproject.backend.model.entities.Puja;
import es.udc.paproject.backend.model.entities.PujaDao;
import es.udc.paproject.backend.model.entities.User;
import es.udc.paproject.backend.model.entities.UserDao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(classes = Application.class)
@ActiveProfiles("test")
@Transactional
class ProductoIntegrationTest {

    @Autowired
    private ProductoDao productoDao;
    @Autowired
    private CategoriaDao categoriaDao;
    @Autowired
    private UserDao userDao;
    @Autowired
    private PujaDao pujaDao;

    private User publisher;
    private Categoria category;

    @BeforeEach
    void setUp() {
        String suffix = UUID.randomUUID().toString();
        publisher = new User("seller" + suffix, "password", "Seller",
                "Name", suffix + "@example.com");
        publisher.setRole(User.RoleType.USER);
        publisher = userDao.save(publisher);
        category = categoriaDao.save(new Categoria("Category" + suffix));
    }

    @Test
    void obtenerTiempoRestanteWorksWithPersistedFutureAuction() {
        LocalDateTime end = LocalDateTime.now().plusMinutes(30).withNano(0);
        Producto producto = guardarProducto(end, LocalDateTime.now().withNano(0));
        Producto recuperado = productoDao.findById(producto.getId()).orElseThrow();

        Long minutosRestantes = recuperado.obtenerTiempoRestante();
        assertTrue(minutosRestantes >= 29 && minutosRestantes <= 30);
    }

    @Test
    void obtenerTiempoRestanteIsNegativeForPersistedExpiredAuction() {
        Producto producto = guardarProducto(LocalDateTime.now().minusMinutes(30).withNano(0),
                LocalDateTime.now().minusHours(1).withNano(0));
        Producto recuperado = productoDao.findById(producto.getId()).orElseThrow();
        assertTrue(recuperado.obtenerTiempoRestante() < 0);
    }

    @Test
    void tienePujasIsFalseForPersistedProductWithoutWinningBid() {
        Producto producto = guardarProducto(LocalDateTime.now().plusMinutes(30).withNano(0),
                LocalDateTime.now().withNano(0));
        Producto recuperado = productoDao.findById(producto.getId()).orElseThrow();
        assertFalse(recuperado.tienePujas());
    }

    @Test
    void tienePujasIsTrueForPersistedProductWithWinningBid() {
        Producto producto = guardarProducto(LocalDateTime.now().plusMinutes(30).withNano(0),
                LocalDateTime.now().withNano(0));
        Puja puja = pujaDao.save(new Puja(publisher, producto, 15.0));
        producto.setPujaGanadora(puja);
        productoDao.save(producto);

        Producto recuperado = productoDao.findById(producto.getId()).orElseThrow();
        assertTrue(recuperado.tienePujas());
    }

    private Producto guardarProducto(LocalDateTime fechaFin, LocalDateTime fechaPublicacion) {
        Producto producto = new Producto("Producto", "Descripción", fechaPublicacion, fechaFin,
                10.0, 10.0, "Envío", category, publisher);
        return productoDao.save(producto);
    }
}
