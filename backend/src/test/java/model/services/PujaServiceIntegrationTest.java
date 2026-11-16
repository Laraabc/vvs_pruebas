package model.services;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;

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
import es.udc.paproject.backend.model.entities.User;
import es.udc.paproject.backend.model.entities.User.RoleType;
import es.udc.paproject.backend.model.entities.UserDao;
import es.udc.paproject.backend.model.exceptions.InstanceNotFoundException;
import es.udc.paproject.backend.model.exceptions.PujaFueraDePlazoException;
import es.udc.paproject.backend.model.exceptions.PujaUsuarioPublicadorException;
import es.udc.paproject.backend.model.exceptions.PujaValorNoValidoException;
import es.udc.paproject.backend.model.services.Block;
import es.udc.paproject.backend.model.services.PujaService;

@SpringBootTest(classes = Application.class)
@ActiveProfiles("test")
@Transactional
public class PujaServiceIntegrationTest {

    @Autowired
    private PujaService pujaService;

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

    private Categoria crearCategoria(String nombre) {
        Categoria categoria = new Categoria(nombre);
        categoriaDao.save(categoria);
        return categoria;
    }

    private Producto crearProducto(User publicador, Categoria categoria, Double precioSalida, int duracionHoras) {
        LocalDateTime ahora = LocalDateTime.now();
        LocalDateTime fin = ahora.plusHours(duracionHoras);
        Producto producto = new Producto("Producto prueba", "Descripcion", ahora, fin,
                precioSalida, precioSalida, "Envio rapido", categoria, publicador);
        productoDao.save(producto);
        return producto;
    }

    //Casos de exito

    @Test
    public void testInsertarPujaValidaRetornaObjetoNoNulo() throws InstanceNotFoundException,
            PujaFueraDePlazoException, PujaUsuarioPublicadorException, PujaValorNoValidoException {
        User vendedor = crearUsuario("vendedor1");
        User comprador = crearUsuario("comprador1");
        Categoria categoria = crearCategoria("Cat1");
        Producto producto = crearProducto(vendedor, categoria, 10.0, 24);

        Puja puja = pujaService.insertarPuja(15.0, producto.getId(), comprador.getId());

        assertNotNull(puja);
    }

    @Test
    public void testInsertarPujaValidaGuardaValorCorrecto() throws InstanceNotFoundException,
            PujaFueraDePlazoException, PujaUsuarioPublicadorException, PujaValorNoValidoException {
        User vendedor = crearUsuario("vendedor2");
        User comprador = crearUsuario("comprador2");
        Categoria categoria = crearCategoria("Cat2");
        Producto producto = crearProducto(vendedor, categoria, 20.0, 24);

        Puja puja = pujaService.insertarPuja(25.0, producto.getId(), comprador.getId());

        assertEquals(25.0, puja.getValor());
    }

    //Casos en la frontera

    @Test
    public void testInsertarPujaPrimeraFronteraExactaPrecioSalida() throws InstanceNotFoundException,
            PujaFueraDePlazoException, PujaUsuarioPublicadorException, PujaValorNoValidoException {
        User vendedor = crearUsuario("vendedorFrontera1");
        User comprador = crearUsuario("compradorFrontera1");
        Categoria categoria = crearCategoria("CatFrontera1");
        Producto producto = crearProducto(vendedor, categoria, 10.0, 24);

        //pujar exactamente el precio de salida
        Puja puja = pujaService.insertarPuja(10.0, producto.getId(), comprador.getId());

        assertEquals(10.0, puja.getValor());
    }

    @Test
    public void testInsertarPujaPrimeraMenorQuePrecioSalidaLanzaExcepcion() {
        User vendedor = crearUsuario("vendedorFrontera2");
        User comprador = crearUsuario("compradorFrontera2");
        Categoria categoria = crearCategoria("CatFrontera2");
        Producto producto = crearProducto(vendedor, categoria, 10.0, 24);

        //pujar un precio menor que el de salida
        assertThrows(PujaValorNoValidoException.class,
                () -> pujaService.insertarPuja(9.9, producto.getId(), comprador.getId()));
    }

    @Test
    public void testInsertarSegundaPujaIgualAlValorActualLanzaExcepcion() throws InstanceNotFoundException,
            PujaFueraDePlazoException, PujaUsuarioPublicadorException, PujaValorNoValidoException {
        User vendedor = crearUsuario("vendedorSegunda1");
        User comprador1 = crearUsuario("compradorSegunda1");
        User comprador2 = crearUsuario("compradorSegunda2");
        Categoria categoria = crearCategoria("CatSegunda1");
        Producto producto = crearProducto(vendedor, categoria, 10.0, 24);

        pujaService.insertarPuja(15.0, producto.getId(), comprador1.getId());

        //Con pujas previas, no puedes pujar lo mismo que ya está
        assertThrows(PujaValorNoValidoException.class,
                () -> pujaService.insertarPuja(producto.getValorActual(), producto.getId(), comprador2.getId()));
    }

    //Reglas de negocio

    @Test
    public void testInsertarPujaUsuarioPublicadorLanzaExcepcion() {
        User vendedor = crearUsuario("vendedorMismo");
        Categoria categoria = crearCategoria("CatMismo");
        Producto producto = crearProducto(vendedor, categoria, 10.0, 24);

        //El que sube la puja no puede pujar
        assertThrows(PujaUsuarioPublicadorException.class,
                () -> pujaService.insertarPuja(15.0, producto.getId(), vendedor.getId()));
    }

    @Test
    public void testInsertarPujaFueraDePlazoLanzaExcepcion() {
        User vendedor = crearUsuario("vendedorPlazo");
        User comprador = crearUsuario("compradorPlazo");
        Categoria categoria = crearCategoria("CatPlazo");
        //se agotó el tiempo para pujar
        Producto producto = crearProducto(vendedor, categoria, 10.0, -1);

        assertThrows(PujaFueraDePlazoException.class,
                () -> pujaService.insertarPuja(15.0, producto.getId(), comprador.getId()));
    }

    @Test
    public void testInsertarPujaProductoNoExistenteLanzaExcepcion() {
        User comprador = crearUsuario("compradorNoExiste");

        assertThrows(InstanceNotFoundException.class,
                () -> pujaService.insertarPuja(15.0, -1L, comprador.getId()));
    }

    //Consultar bloque de pujas de un usuario
    
    @Test
    public void testGetPujasByUserDevuelvePujasDelUsuario() throws InstanceNotFoundException,
            PujaFueraDePlazoException, PujaUsuarioPublicadorException, PujaValorNoValidoException {
        User vendedor = crearUsuario("vendedorList");
        User comprador = crearUsuario("compradorList");
        Categoria categoria = crearCategoria("CatList");
        Producto producto = crearProducto(vendedor, categoria, 10.0, 24);

        pujaService.insertarPuja(15.0, producto.getId(), comprador.getId());
        Block<Puja> block = pujaService.getPujasByUser(comprador.getId(), 0, 10);

        assertEquals(1, block.getItems().size());
    }
}