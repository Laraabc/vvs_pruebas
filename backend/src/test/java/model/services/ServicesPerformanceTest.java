package model.services;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.SliceImpl;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import es.udc.paproject.backend.model.entities.Categoria;
import es.udc.paproject.backend.model.entities.CategoriaDao;
import es.udc.paproject.backend.model.entities.Producto;
import es.udc.paproject.backend.model.entities.ProductoDao;
import es.udc.paproject.backend.model.entities.Puja;
import es.udc.paproject.backend.model.entities.PujaDao;
import es.udc.paproject.backend.model.entities.User;
import es.udc.paproject.backend.model.entities.UserDao;
import es.udc.paproject.backend.model.services.CatalogServiceImpl;
import es.udc.paproject.backend.model.services.PermissionChecker;
import es.udc.paproject.backend.model.services.ProductoServiceImpl;
import es.udc.paproject.backend.model.services.PujaServiceImpl;
import es.udc.paproject.backend.model.services.UserServiceImpl;
import etm.core.aggregation.Aggregate;
import etm.core.monitor.EtmMonitor;
import etm.core.monitor.EtmPoint;
import etm.core.monitor.NestedMonitor;
import etm.core.renderer.SimpleTextRenderer;


@ExtendWith(MockitoExtension.class)
class ServicesPerformanceTest {

    private static final int WARMUP = 5;
    private static final int ITERACIONES = 50;
    private static final int NUM_PRODUCTOS = 30;
    private static final int PAGE_SIZE = 10;
    private static final double PRECIO_SALIDA = 10.0;

    private static final Long VENDEDOR_ID = 1L;
    private static final Long COMPRADOR_ID = 2L;
    private static final Long CATEGORIA_ID = 3L;

    private static final double UMBRAL_CONSULTA_MS = 5;
    private static final double UMBRAL_ESCRITURA_MS = 10;
    private static final double UMBRAL_USUARIO_MS = 5;

    private static EtmMonitor monitor;

    @Mock
    private CategoriaDao categoriaDao;

    @Mock
    private ProductoDao productoDao;

    @Mock
    private PujaDao pujaDao;

    @Mock
    private UserDao userDao;

    @Mock
    private PermissionChecker permissionChecker;

    @Mock
    private BCryptPasswordEncoder passwordEncoder;

    @InjectMocks
    private CatalogServiceImpl catalogService;

    @InjectMocks
    private ProductoServiceImpl productoService;

    @InjectMocks
    private PujaServiceImpl pujaService;

    @InjectMocks
    private UserServiceImpl userService;

    private User vendedor;
    private User comprador;
    private Categoria categoria;
    private Producto producto;
    private List<Producto> productos;
    private int pujasRealizadas;

    @FunctionalInterface
    private interface Operacion {
        void ejecutar(int i) throws Exception;
    }

    @BeforeAll
    static void iniciarMonitor() {
        monitor = new NestedMonitor();
        monitor.start();
    }

    @AfterAll
    static void mostrarResultadosYPararMonitor() {
        monitor.render(new SimpleTextRenderer());
        monitor.stop();
    }

    @BeforeEach
    void crearDatos() {
        vendedor = crearUsuario(VENDEDOR_ID, "perfVendedor");
        comprador = crearUsuario(COMPRADOR_ID, "perfComprador");
        categoria = new Categoria("PerfCategoria");
        categoria.setId(CATEGORIA_ID);
        productos = new ArrayList<>();
        for (int i = 0; i < NUM_PRODUCTOS; i++) {
            producto = crearProducto((long) i, "Producto rendimiento " + i);
            productos.add(producto);
        }
    }

    private User crearUsuario(Long id, String userName) {
        User user = new User(userName, "password", "Nombre", "Apellido", userName + "@udc.es");
        user.setId(id);
        user.setRole(User.RoleType.USER);
        return user;
    }

    private Producto crearProducto(Long id, String nombre) {
        LocalDateTime ahora = LocalDateTime.now().withNano(0);
        Producto nuevo = new Producto(nombre, "Descripcion", ahora, ahora.plusMinutes(60),
                PRECIO_SALIDA, PRECIO_SALIDA, "Envio por correo", categoria, vendedor);
        nuevo.setId(id);
        return nuevo;
    }

    private void registrarUsuario(String userName) throws Exception {
        userService.signUp(new User(userName, "password", "Nombre", "Apellido", userName + "@udc.es"));
    }

    private Producto insertarProducto(String nombre) throws Exception {
        return productoService.insertarProducto(nombre, "Descripcion", 60, PRECIO_SALIDA,
                "Envio por correo", CATEGORIA_ID, VENDEDOR_ID);
    }

    private SliceImpl<Producto> primeraPagina() {
        return new SliceImpl<>(productos.subList(0, PAGE_SIZE), PageRequest.of(0, PAGE_SIZE), true);
    }

    private static double medir(String nombrePunto, int iteraciones, Operacion operacion)
            throws Exception {
        for (int i = 0; i < WARMUP; i++) {
            operacion.ejecutar(-1 - i);
        }
        for (int i = 0; i < iteraciones; i++) {
            EtmPoint point = monitor.createPoint(nombrePunto);
            try {
                operacion.ejecutar(i);
            } finally {
                point.collect();
            }
        }
        return mediaDe(nombrePunto);
    }

    @SuppressWarnings("unchecked")
    private static double mediaDe(String nombrePunto) {
        Map<String, Aggregate> resultados = new HashMap<>();
        monitor.render(points -> resultados.putAll((Map<String, Aggregate>) points));
        return resultados.get(nombrePunto).getAverage();
    }

    @Test
    void testRendimientoBusquedaProductosPorPalabraClaveBajoUmbralConsulta() throws Exception {
        when(productoDao.find(null, "rendimiento", 0, PAGE_SIZE)).thenReturn(primeraPagina());

        double media = medir("CatalogService:findProductos(keywords)", ITERACIONES,
                i -> catalogService.findProductos(null, "rendimiento", 0, PAGE_SIZE));

        assertTrue(media < UMBRAL_CONSULTA_MS, "Media: " + media + " ms");
    }

    @Test
    void testRendimientoBusquedaProductosPorCategoriaBajoUmbralConsulta() throws Exception {
        when(productoDao.find(CATEGORIA_ID, null, 0, PAGE_SIZE)).thenReturn(primeraPagina());

        double media = medir("CatalogService:findProductos(categoria)", ITERACIONES,
                i -> catalogService.findProductos(CATEGORIA_ID, null, 0, PAGE_SIZE));

        assertTrue(media < UMBRAL_CONSULTA_MS, "Media: " + media + " ms");
    }

    @Test
    void testRendimientoListadoCategoriasBajoUmbralConsulta() throws Exception {
        when(categoriaDao.findAll(Sort.by(Sort.Direction.ASC, "name"))).thenReturn(List.of(categoria));

        double media = medir("CatalogService:findAllCategorias", ITERACIONES,
                i -> catalogService.findAllCategorias());

        assertTrue(media < UMBRAL_CONSULTA_MS, "Media: " + media + " ms");
    }

    @Test
    void testRendimientoDetalleProductoBajoUmbralConsulta() throws Exception {
        when(productoDao.findById(producto.getId())).thenReturn(Optional.of(producto));

        double media = medir("CatalogService:verDetallesProducto", ITERACIONES,
                i -> catalogService.verDetallesProducto(producto.getId()));

        assertTrue(media < UMBRAL_CONSULTA_MS, "Media: " + media + " ms");
    }

    @Test
    void testRendimientoInsertarProductoBajoUmbralEscritura() throws Exception {
        when(permissionChecker.checkUser(VENDEDOR_ID)).thenReturn(vendedor);
        when(categoriaDao.findById(CATEGORIA_ID)).thenReturn(Optional.of(categoria));

        double media = medir("ProductoService:insertarProducto", ITERACIONES,
                i -> insertarProducto("Nuevo producto " + i));

        assertTrue(media < UMBRAL_ESCRITURA_MS, "Media: " + media + " ms");
    }

    @Test
    void testRendimientoProductosPorUsuarioBajoUmbralConsulta() throws Exception {
        when(userDao.findById(VENDEDOR_ID)).thenReturn(Optional.of(vendedor));
        when(productoDao.findByPublicadorOrderByFechaFinPujaDesc(vendedor, PageRequest.of(0, PAGE_SIZE)))
                .thenReturn(primeraPagina());

        double media = medir("ProductoService:verProductosPorUsuario", ITERACIONES,
                i -> productoService.verProductosPorUsuario(VENDEDOR_ID, 0, PAGE_SIZE));

        assertTrue(media < UMBRAL_CONSULTA_MS, "Media: " + media + " ms");
    }

    @Test
    void testRendimientoInsertarPujaBajoUmbralEscritura() throws Exception {
        when(permissionChecker.checkUser(COMPRADOR_ID)).thenReturn(comprador);
        when(productoDao.findById(producto.getId())).thenReturn(Optional.of(producto));
        pujasRealizadas = 0;

        double media = medir("PujaService:insertarPuja", ITERACIONES,
                i -> pujaService.insertarPuja(PRECIO_SALIDA + pujasRealizadas++,
                        producto.getId(), COMPRADOR_ID));

        assertTrue(media < UMBRAL_ESCRITURA_MS, "Media: " + media + " ms");
    }

    @Test
    void testRendimientoPujasPorUsuarioBajoUmbralConsulta() throws Exception {
        List<Puja> pujas = new ArrayList<>();
        for (int i = 0; i < NUM_PRODUCTOS / 2; i++) {
            pujas.add(new Puja((long) i, comprador, producto, PRECIO_SALIDA + i, LocalDateTime.now()));
        }
        PageRequest pagina = PageRequest.of(0, PAGE_SIZE, Sort.by("fecha").descending());
        when(userDao.findById(COMPRADOR_ID)).thenReturn(Optional.of(comprador));
        when(pujaDao.findByUserOrderByFechaDesc(comprador, pagina))
                .thenReturn(new PageImpl<>(pujas.subList(0, PAGE_SIZE), pagina, pujas.size()));

        double media = medir("PujaService:getPujasByUser", ITERACIONES,
                i -> pujaService.getPujasByUser(COMPRADOR_ID, 0, PAGE_SIZE));

        assertTrue(media < UMBRAL_CONSULTA_MS, "Media: " + media + " ms");
    }

    @Test
    void testRendimientoLoginBajoUmbralUsuario() throws Exception {
        when(userDao.findByUserName("perfComprador")).thenReturn(Optional.of(comprador));
        when(passwordEncoder.matches("password", comprador.getPassword())).thenReturn(true);

        double media = medir("UserService:login", ITERACIONES,
                i -> userService.login("perfComprador", "password"));

        assertTrue(media < UMBRAL_USUARIO_MS, "Media: " + media + " ms");
    }

    @Test
    void testRendimientoRegistroUsuarioBajoUmbralUsuario() throws Exception {
        when(userDao.existsByUserName(anyString())).thenReturn(false);
        when(passwordEncoder.encode("password")).thenReturn("encoded-password");

        double media = medir("UserService:signUp", ITERACIONES,
                i -> registrarUsuario("perfNuevo" + i));

        assertTrue(media < UMBRAL_USUARIO_MS, "Media: " + media + " ms");
    }
}
