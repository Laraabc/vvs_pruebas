package model.services;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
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
import es.udc.paproject.backend.rest.dtos.PujaConversor;
import es.udc.paproject.backend.rest.dtos.VerPujaDto;
import es.udc.paproject.backend.model.entities.EstadosPuja;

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

    @Test
    public void testInsertarSegundaPujaSuperaGanadoraPorMenosDe50CentimosActualizaPujaGanadora()
            throws InstanceNotFoundException, PujaFueraDePlazoException, PujaUsuarioPublicadorException,
            PujaValorNoValidoException {
        User vendedor = crearUsuario("vendedorMenos50");
        User comprador1 = crearUsuario("compradorMenos50a");
        User comprador2 = crearUsuario("compradorMenos50b");
        Categoria categoria = crearCategoria("CatMenos50");
        Producto producto = crearProducto(vendedor, categoria, 10.0, 24);

        pujaService.insertarPuja(15.0, producto.getId(), comprador1.getId());
        Puja nuevaPuja = pujaService.insertarPuja(15.2, producto.getId(), comprador2.getId());

        assertEquals(nuevaPuja, producto.getPujaGanadora());
    }

    @Test
    public void testInsertarSegundaPujaSuperaGanadoraPorMenosDe50CentimosValorActualNoSuperaLaPuja()
            throws InstanceNotFoundException, PujaFueraDePlazoException, PujaUsuarioPublicadorException,
            PujaValorNoValidoException {
        User vendedor = crearUsuario("vendedorMenos50VA");
        User comprador1 = crearUsuario("compradorMenos50VAa");
        User comprador2 = crearUsuario("compradorMenos50VAb");
        Categoria categoria = crearCategoria("CatMenos50VA");
        Producto producto = crearProducto(vendedor, categoria, 10.0, 24);

        pujaService.insertarPuja(15.0, producto.getId(), comprador1.getId());
        pujaService.insertarPuja(15.2, producto.getId(), comprador2.getId());

        assertTrue(producto.getValorActual() <= 15.2);
    }

    @Test
    public void testInsertarPujaValorNullIntentaGuardarLaPuja() {
        User vendedor = crearUsuario("vendedorNull");
        User comprador = crearUsuario("compradorNull");
        Categoria categoria = crearCategoria("CatNull");
        Producto producto = crearProducto(vendedor, categoria, 10.0, 24);

        assertThrows(DataIntegrityViolationException.class,
                () -> pujaService.insertarPuja(null, producto.getId(), comprador.getId()));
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
    @Test
    public void testGetPujasByUserSinPujasDevuelveBloqueVacio() throws InstanceNotFoundException {
        User comprador = crearUsuario("compradorSinPujas");

        Block<Puja> block = pujaService.getPujasByUser(comprador.getId(), 0, 10);

        assertTrue(block.getItems().isEmpty());
    }

    @Test
    public void testPujaGettersYSettersEnIntegracion() throws InstanceNotFoundException,
            PujaFueraDePlazoException, PujaUsuarioPublicadorException, PujaValorNoValidoException {
        User vendedor = crearUsuario("vendedorGS");
        User comprador = crearUsuario("compradorGS");
        Categoria categoria = crearCategoria("CatGS");
        Producto producto = crearProducto(vendedor, categoria, 10.0, 24);
        Puja puja = pujaService.insertarPuja(15.0, producto.getId(), comprador.getId());

        puja.setValor(18.0);
        puja.setFecha(LocalDateTime.now());
        puja.setUser(comprador);
        puja.setProducto(producto);

        assertEquals(18.0, puja.getValor());
    }

    @Test
    public void testPujaGettersYSettersConNullEnIntegracion() {
        Puja puja = new Puja();
        puja.setId(50L);
        puja.setValor(null);
        puja.setFecha(null);
        puja.setUser(null);
        puja.setProducto(null);

        assertEquals(50L, puja.getId());
    }

    @Test
    public void testBlockEqualsEnIntegracion() throws InstanceNotFoundException,
            PujaFueraDePlazoException, PujaUsuarioPublicadorException, PujaValorNoValidoException {
        User vendedor = crearUsuario("vendedorBlockEq");
        User comprador = crearUsuario("compradorBlockEq");
        Categoria categoria = crearCategoria("CatBlockEq");
        Producto producto = crearProducto(vendedor, categoria, 10.0, 24);
        pujaService.insertarPuja(15.0, producto.getId(), comprador.getId());

        Block<Puja> b1 = pujaService.getPujasByUser(comprador.getId(), 0, 10);
        Block<Puja> b2 = new Block<>(List.copyOf(b1.getItems()), false);

        assertEquals(b1, b2);
    }

    @Test
    public void testBlockHashCodeEnIntegracion() throws InstanceNotFoundException,
            PujaFueraDePlazoException, PujaUsuarioPublicadorException, PujaValorNoValidoException {
        User vendedor = crearUsuario("vendedorBlockHash");
        User comprador = crearUsuario("compradorBlockHash");
        Categoria categoria = crearCategoria("CatBlockHash");
        Producto producto = crearProducto(vendedor, categoria, 10.0, 24);
        pujaService.insertarPuja(15.0, producto.getId(), comprador.getId());

        Block<Puja> b1 = pujaService.getPujasByUser(comprador.getId(), 0, 10);
        Block<Puja> b2 = new Block<>(List.copyOf(b1.getItems()), false);

        assertEquals(b1.hashCode(), b2.hashCode());
    }

    @Test
    public void testPujaConversorEnIntegracion() throws InstanceNotFoundException,
            PujaFueraDePlazoException, PujaUsuarioPublicadorException, PujaValorNoValidoException {
        User vendedor = crearUsuario("vendedorConv");
        User comprador = crearUsuario("compradorConv");
        Categoria categoria = crearCategoria("CatConv");
        Producto producto = crearProducto(vendedor, categoria, 10.0, 24);
        Puja puja = pujaService.insertarPuja(15.0, producto.getId(), comprador.getId());

        VerPujaDto dto = PujaConversor.toVerPujaDto(puja);

        assertEquals(15.0, dto.getMaxPujado());
    }
    @Test
    public void testPujaObtenerEstadoActualGanando() throws InstanceNotFoundException,
            PujaFueraDePlazoException, PujaUsuarioPublicadorException, PujaValorNoValidoException {
        User vendedor = crearUsuario("vendedorEstado1");
        User comprador = crearUsuario("compradorEstado1");
        Categoria categoria = crearCategoria("CatEstado1");
        Producto producto = crearProducto(vendedor, categoria, 10.0, 24);

        Puja puja = pujaService.insertarPuja(15.0, producto.getId(), comprador.getId());

        assertEquals(EstadosPuja.GANANDO, puja.obtenerEstadoActual());
    }

    @Test
    public void testPujaObtenerEstadoActualPerdedora() throws InstanceNotFoundException,
            PujaFueraDePlazoException, PujaUsuarioPublicadorException, PujaValorNoValidoException {
        User vendedor = crearUsuario("vendedorEstado2");
        User comprador1 = crearUsuario("compradorEstado2");
        User comprador2 = crearUsuario("compradorEstado3");
        Categoria categoria = crearCategoria("CatEstado2");
        Producto producto = crearProducto(vendedor, categoria, 10.0, 24);

        Puja primera = pujaService.insertarPuja(15.0, producto.getId(), comprador1.getId());
        pujaService.insertarPuja(20.0, producto.getId(), comprador2.getId());

        assertEquals(EstadosPuja.PERDEDORA, primera.obtenerEstadoActual());
    }
    
    @Test
    public void testBlockEqualsDistintoDevuelveFalseEnIntegracion() throws InstanceNotFoundException,
            PujaFueraDePlazoException, PujaUsuarioPublicadorException, PujaValorNoValidoException {
        User vendedor = crearUsuario("vendedorBlockEq2");
        User comprador = crearUsuario("compradorBlockEq2");
        Categoria categoria = crearCategoria("CatBlockEq2");
        Producto producto = crearProducto(vendedor, categoria, 10.0, 24);
        pujaService.insertarPuja(15.0, producto.getId(), comprador.getId());

        Block<Puja> b1 = pujaService.getPujasByUser(comprador.getId(), 0, 10);
        Block<Puja> b2 = new Block<>(List.of(), false);

        assertNotEquals(b1, b2);
    }

    @Test
    public void testBlockHashCodeDistintoEnIntegracion() throws InstanceNotFoundException,
            PujaFueraDePlazoException, PujaUsuarioPublicadorException, PujaValorNoValidoException {
        User vendedor = crearUsuario("vendedorBlockHash2");
        User comprador = crearUsuario("compradorBlockHash2");
        Categoria categoria = crearCategoria("CatBlockHash2");
        Producto producto = crearProducto(vendedor, categoria, 10.0, 24);
        pujaService.insertarPuja(15.0, producto.getId(), comprador.getId());

        Block<Puja> b1 = pujaService.getPujasByUser(comprador.getId(), 0, 10);
        Block<Puja> b2 = new Block<>(List.of(), true);

        assertNotEquals(b1.hashCode(), b2.hashCode());
    }

    @Test
    public void testBlockHashCodeConItemsCalculaValorEsperadoEnIntegracion() throws InstanceNotFoundException,
            PujaFueraDePlazoException, PujaUsuarioPublicadorException, PujaValorNoValidoException {
        User vendedor = crearUsuario("vendedorBlockHash3");
        User comprador = crearUsuario("compradorBlockHash3");
        Categoria categoria = crearCategoria("CatBlockHash3");
        Producto producto = crearProducto(vendedor, categoria, 10.0, 24);
        pujaService.insertarPuja(15.0, producto.getId(), comprador.getId());

        Block<Puja> block = pujaService.getPujasByUser(comprador.getId(), 0, 10);

        assertEquals(31 * (31 + 1237) + block.getItems().hashCode(), block.hashCode());
    }

    @Test
    public void testPujaConversorToVerPujaDtoEstadoGanandoEnIntegracion() throws InstanceNotFoundException,
            PujaFueraDePlazoException, PujaUsuarioPublicadorException, PujaValorNoValidoException {
        User vendedor = crearUsuario("vendedorConv2");
        User comprador = crearUsuario("compradorConv2");
        Categoria categoria = crearCategoria("CatConv2");
        Producto producto = crearProducto(vendedor, categoria, 10.0, 24);
        Puja puja = pujaService.insertarPuja(15.0, producto.getId(), comprador.getId());

        VerPujaDto dto = PujaConversor.toVerPujaDto(puja);

        assertEquals(EstadosPuja.GANANDO, dto.getEstado());
    }

    @Test
    public void testPujaConversorToVerPujaDtosConElementosEnIntegracion() throws InstanceNotFoundException,
            PujaFueraDePlazoException, PujaUsuarioPublicadorException, PujaValorNoValidoException {
        User vendedor = crearUsuario("vendedorConvs1");
        User comprador = crearUsuario("compradorConvs1");
        Categoria categoria = crearCategoria("CatConvs1");
        Producto producto = crearProducto(vendedor, categoria, 10.0, 24);
        pujaService.insertarPuja(15.0, producto.getId(), comprador.getId());

        Block<Puja> block = pujaService.getPujasByUser(comprador.getId(), 0, 10);
        List<VerPujaDto> dtos = PujaConversor.toVerPujaDtos(block.getItems());

        assertEquals(1, dtos.size());
    }

    @Test
    public void testPujaConversorToVerPujaDtosVacioEnIntegracion() {
        List<VerPujaDto> dtos = PujaConversor.toVerPujaDtos(List.of());

        assertTrue(dtos.isEmpty());
    }
}