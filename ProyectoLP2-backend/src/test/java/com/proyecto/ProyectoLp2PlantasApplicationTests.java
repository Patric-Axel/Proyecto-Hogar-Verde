package com.proyecto;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
class ProyectoLp2PlantasApplicationTests {
	@Autowired
	MockMvc mvc;

	@Test
	void contextLoads() {
	}

	@Test
	void publicaOpenApiYProtegeUsuarios() throws Exception {
		mvc.perform(get("/v3/api-docs"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.info.title").value("API Venta de Plantas"));
		mvc.perform(get("/api/v1/productos")).andExpect(status().isOk());
		mvc.perform(get("/api/v1/catalogos/categorias")).andExpect(status().isOk());
		mvc.perform(get("/api/v1/catalogos/roles")).andExpect(status().isUnauthorized());
		mvc.perform(get("/api/v1/usuarios")).andExpect(status().isUnauthorized());
		mvc.perform(get("/api/v1/reportes/ventas/pdf")).andExpect(status().isUnauthorized());
	}

}
