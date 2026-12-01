package model.entities;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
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
import es.udc.paproject.backend.model.entities.User.RoleType;
import es.udc.paproject.backend.model.entities.UserDao;

@SpringBootTest(classes = Application.class)
@ActiveProfiles("test")
@Transactional
public class PujaDaoIntegrationTest {

    @Autowired
    private PujaDao pujaDao;

    @Autowired
    private UserDao userDao;

    @Autowired
    private ProductoDao productoDao;

    @Autowired
    private CategoriaDao categoriaDao;

    private User crearUsuario(String userName) {
        User user = new User(userName, "password", "Nombre", "Apellido", userName + "@udc.es");
        user.setRole(RoleType.USER);
        userDao.save(user);
        return user;
    }

    private Producto crearProducto(User vendedor) {
        Categoria cat = new Categoria("CatDao_" + vendedor.getUserName());
        categoriaDao.save(cat);
        LocalDateTime ahora = LocalDateTime.now();
        Producto producto = new Producto("ProdDao", "Desc", ahora, ahora.plusHours(24),
                10.0, 10.0, "Envio", cat, vendedor);
        productoDao.save(producto);
        return producto;
    }

    @Test
    public void testFindByUserOrderByFechaDescSinPujas() {
        User comprador = crearUsuario("compSinPujas");

        Page<Puja> page = pujaDao.findByUserOrderByFechaDesc(comprador, PageRequest.of(0, 10));

        assertTrue(page.isEmpty());
    }

    @Test
    public void testFindByUserOrderByFechaDescOrdenadasMasRecientePrimero() {
        User vendedor = crearUsuario("vendOrden");
        User comprador = crearUsuario("compOrden");
        Producto producto = crearProducto(vendedor);

        Puja antigua = new Puja(null, comprador, producto, 15.0, LocalDateTime.now().minusHours(2));
        Puja reciente = new Puja(null, comprador, producto, 20.0, LocalDateTime.now().minusMinutes(5));
        pujaDao.save(antigua);
        pujaDao.save(reciente);

        Page<Puja> page = pujaDao.findByUserOrderByFechaDesc(comprador, PageRequest.of(0, 10));

        assertEquals(20.0, page.getContent().get(0).getValor());
    }

    @Test
    public void testFindByUserOrderByFechaDescPaginacionHasNext() {
        User vendedor = crearUsuario("vendPag");
        User comprador = crearUsuario("compPag");
        Producto producto = crearProducto(vendedor);

        pujaDao.save(new Puja(null, comprador, producto, 12.0, LocalDateTime.now().minusMinutes(10)));
        pujaDao.save(new Puja(null, comprador, producto, 15.0, LocalDateTime.now().minusMinutes(5)));

        Page<Puja> page = pujaDao.findByUserOrderByFechaDesc(comprador, PageRequest.of(0, 1));

        assertTrue(page.hasNext());
    }

    @Test
    public void testFindByUserOrderByFechaDescFiltraPorUsuario() {
        User vendedor = crearUsuario("vendFiltro");
        User comprador1 = crearUsuario("compFiltro1");
        User comprador2 = crearUsuario("compFiltro2");
        Producto producto = crearProducto(vendedor);

        pujaDao.save(new Puja(null, comprador1, producto, 15.0, LocalDateTime.now()));
        pujaDao.save(new Puja(null, comprador2, producto, 20.0, LocalDateTime.now()));

        Page<Puja> page = pujaDao.findByUserOrderByFechaDesc(comprador1, PageRequest.of(0, 10));

        assertEquals(1, page.getTotalElements());
    }
}