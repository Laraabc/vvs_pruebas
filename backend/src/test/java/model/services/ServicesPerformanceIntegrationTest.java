package model.services;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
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
import es.udc.paproject.backend.model.entities.User;
import es.udc.paproject.backend.model.services.CatalogService;
import es.udc.paproject.backend.model.services.ProductoService;
import es.udc.paproject.backend.model.services.PujaService;
import es.udc.paproject.backend.model.services.UserService;
import etm.core.aggregation.Aggregate;
import etm.core.configuration.BasicEtmConfigurator;
import etm.core.configuration.EtmManager;
import etm.core.monitor.EtmMonitor;
import etm.core.monitor.EtmPoint;
import etm.core.renderer.SimpleTextRenderer;


@SpringBootTest(classes = Application.class)
@ActiveProfiles("test")
@Transactional
class ServicesPerformanceIntegrationTest {

    private static final int WARMUP = 5;
    private static final int ITERACIONES = 50;
    private static final int ITERACIONES_BCRYPT = 10;
    private static final int NUM_PRODUCTOS = 30;
    private static final int PAGE_SIZE = 10;
    private static final double PRECIO_SALIDA = 10.0;

    private static final double UMBRAL_CONSULTA_MS = 200;
    private static final double UMBRAL_ESCRITURA_MS = 300;
    private static final double UMBRAL_BCRYPT_MS = 1000;

    private static EtmMonitor monitor;

    @Autowired
    private CatalogService catalogService;

    @Autowired
    private ProductoService productoService;

    @Autowired
    private PujaService pujaService;

    @Autowired
    private UserService userService;

    @Autowired
    private CategoriaDao categoriaDao;

    private User vendedor;
    private User comprador;
    private Categoria categoria;
    private Producto producto;
    private int pujasRealizadas;

    @FunctionalInterface
    private interface Operacion {
        void ejecutar(int i) throws Exception;
    }

    @BeforeAll
    static void iniciarMonitor() {
        BasicEtmConfigurator.configure();
        monitor = EtmManager.getEtmMonitor();
        monitor.start();
    }

    @AfterAll
    static void mostrarResultadosYPararMonitor() {
        monitor.render(new SimpleTextRenderer());
        monitor.stop();
    }

    @BeforeEach
    void crearDatos() throws Exception {
        vendedor = registrarUsuario("perfVendedor");
        comprador = registrarUsuario("perfComprador");
        categoria = new Categoria("PerfCategoria");
        categoriaDao.save(categoria);
        for (int i = 0; i < NUM_PRODUCTOS; i++) {
            producto = insertarProducto("Producto rendimiento " + i);
        }
    }

    private User registrarUsuario(String userName) throws Exception {
        User user = new User(userName, "password", "Nombre", "Apellido", userName + "@udc.es");
        userService.signUp(user);
        return user;
    }

    private Producto insertarProducto(String nombre) throws Exception {
        return productoService.insertarProducto(nombre, "Descripcion", 60, PRECIO_SALIDA,
                "Envio por correo", categoria.getId(), vendedor.getId());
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
    void testRendimientoBusquedaProductosPorPalabraClaveBajoUmbralConsultaEnIntegracion() throws Exception {
        double media = medir("CatalogService:findProductos(keywords)", ITERACIONES,
                i -> catalogService.findProductos(null, "rendimiento", 0, PAGE_SIZE));

        assertTrue(media < UMBRAL_CONSULTA_MS, "Media: " + media + " ms");
    }

    @Test
    void testRendimientoBusquedaProductosPorCategoriaBajoUmbralConsultaEnIntegracion() throws Exception {
        double media = medir("CatalogService:findProductos(categoria)", ITERACIONES,
                i -> catalogService.findProductos(categoria.getId(), null, 0, PAGE_SIZE));

        assertTrue(media < UMBRAL_CONSULTA_MS, "Media: " + media + " ms");
    }

    @Test
    void testRendimientoListadoCategoriasBajoUmbralConsultaEnIntegracion() throws Exception {
        double media = medir("CatalogService:findAllCategorias", ITERACIONES,
                i -> catalogService.findAllCategorias());

        assertTrue(media < UMBRAL_CONSULTA_MS, "Media: " + media + " ms");
    }

    @Test
    void testRendimientoDetalleProductoBajoUmbralConsultaEnIntegracion() throws Exception {
        double media = medir("CatalogService:verDetallesProducto", ITERACIONES,
                i -> catalogService.verDetallesProducto(producto.getId()));

        assertTrue(media < UMBRAL_CONSULTA_MS, "Media: " + media + " ms");
    }

    @Test
    void testRendimientoInsertarProductoBajoUmbralEscrituraEnIntegracion() throws Exception {
        double media = medir("ProductoService:insertarProducto", ITERACIONES,
                i -> insertarProducto("Nuevo producto " + i));

        assertTrue(media < UMBRAL_ESCRITURA_MS, "Media: " + media + " ms");
    }

    @Test
    void testRendimientoProductosPorUsuarioBajoUmbralConsultaEnIntegracion() throws Exception {
        double media = medir("ProductoService:verProductosPorUsuario", ITERACIONES,
                i -> productoService.verProductosPorUsuario(vendedor.getId(), 0, PAGE_SIZE));

        assertTrue(media < UMBRAL_CONSULTA_MS, "Media: " + media + " ms");
    }

    @Test
    void testRendimientoInsertarPujaBajoUmbralEscrituraEnIntegracion() throws Exception {
        pujasRealizadas = 0;
        double media = medir("PujaService:insertarPuja", ITERACIONES,
                i -> pujaService.insertarPuja(PRECIO_SALIDA + pujasRealizadas++,
                        producto.getId(), comprador.getId()));

        assertTrue(media < UMBRAL_ESCRITURA_MS, "Media: " + media + " ms");
    }

    @Test
    void testRendimientoPujasPorUsuarioBajoUmbralConsultaEnIntegracion() throws Exception {
        for (int i = 0; i < NUM_PRODUCTOS / 2; i++) {
            pujaService.insertarPuja(PRECIO_SALIDA + i, producto.getId(), comprador.getId());
        }

        double media = medir("PujaService:getPujasByUser", ITERACIONES,
                i -> pujaService.getPujasByUser(comprador.getId(), 0, PAGE_SIZE));

        assertTrue(media < UMBRAL_CONSULTA_MS, "Media: " + media + " ms");
    }

    @Test
    void testRendimientoLoginConBcryptBajoUmbralBcryptEnIntegracion() throws Exception {
        double media = medir("UserService:login", ITERACIONES_BCRYPT,
                i -> userService.login("perfComprador", "password"));

        assertTrue(media < UMBRAL_BCRYPT_MS, "Media: " + media + " ms");
    }

    @Test
    void testRendimientoRegistroUsuarioConBcryptBajoUmbralBcryptEnIntegracion() throws Exception {
        double media = medir("UserService:signUp", ITERACIONES_BCRYPT,
                i -> registrarUsuario("perfNuevo" + i));

        assertTrue(media < UMBRAL_BCRYPT_MS, "Media: " + media + " ms");
    }
}
