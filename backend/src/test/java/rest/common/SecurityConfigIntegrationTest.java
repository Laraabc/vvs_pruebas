package rest.common;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;

import es.udc.paproject.backend.Application;

@SpringBootTest(classes = Application.class)
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SecurityConfigIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CorsConfigurationSource corsConfigurationSource;

    @Test
    void testSecurityFilterChainPermiteEndpointPublicoCategorias() throws Exception {
        MvcResult result = mockMvc.perform(get("/catalog/categories"))
                .andExpect(status().isOk())
                .andReturn();

        assertEquals(200, result.getResponse().getStatus());
    }

    @Test
    void testSecurityFilterChainDeniegaEndpointProtegidoSinToken() throws Exception {
        MvcResult result = mockMvc.perform(post("/pujas"))
                .andExpect(status().isForbidden())
                .andReturn();

        assertEquals(403, result.getResponse().getStatus());
    }

    @Test
    void testCorsConfigurationSourceBeanRegistradoEnContexto() {
        assertNotNull(corsConfigurationSource.getCorsConfiguration(new MockHttpServletRequest("GET", "/catalog/categories")));
    }

    @Test
    void testCorsConfigurationSourcePermiteCualquierCabecera() {
        CorsConfiguration cors = corsConfigurationSource.getCorsConfiguration(
                new MockHttpServletRequest("GET", "/catalog/categories"));

        assertTrue(cors.getAllowedHeaders().contains("*"));
    }

    @Test
    void testCorsPreflightRespondeConCabeceraAllowOrigin() throws Exception {
        MvcResult result = mockMvc.perform(options("/catalog/categories")
                .header("Origin", "http://localhost:3000")
                .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isOk())
                .andReturn();

        assertEquals("http://localhost:3000", result.getResponse().getHeader("Access-Control-Allow-Origin"));
    }
}