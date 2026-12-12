package com.proyecto.saludBucal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import com.proyecto.saludBucal.entity.Cita;
import com.proyecto.saludBucal.entity.EstadoCita;
import com.proyecto.saludBucal.repository.CitaRepository;
import com.proyecto.saludBucal.repository.OdontologoRepository;

@SpringBootTest
class FlujoClinicoIntegrationTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private CitaRepository citaRepository;

    @Autowired
    private OdontologoRepository odontologoRepository;

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void configurarMockMvc() {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .apply(springSecurity())
                .build();
    }

    private String obtenerToken(String username, String password) throws Exception {
        String body = String.format("{\"username\":\"%s\",\"password\":\"%s\"}", username, password);
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        return json.get("token").asText();
    }

    @Test
    void adminPuedeActualizarOdontologo() throws Exception {
        String tokenAdmin = obtenerToken("admin", "Admin123*");
        Integer odontologoId = odontologoRepository.findAll().get(0).getId();

        String payload = """
                {
                  "dni": "10293847",
                  "nombres": "Carlos Alberto",
                  "apellidos": "Mendoza Editado"
                }
                """;

        mockMvc.perform(put("/api/odontologos/" + odontologoId)
                        .header("Authorization", "Bearer " + tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.apellidos").value("Mendoza Editado"));
    }

    @Test
    void odontologoPuedeAtenderCitaProgramadaYRecepcionNoPuede() throws Exception {
        Cita citaProgramada = citaRepository.findAll().stream()
                .filter(c -> c.getEstado() == EstadoCita.PROGRAMADA)
                .findFirst()
                .orElseThrow();

        String payloadAtencion = String.format("""
                {
                  "pacienteId": %d,
                  "citaId": %d,
                  "fecha": "%s",
                  "diagnostico": "Evaluación de rutina",
                  "tratamiento": "Limpieza dental completa"
                }
                """, citaProgramada.getPaciente().getId(), citaProgramada.getId(), LocalDate.now());

        // Recepción no tiene permiso para registrar atenciones clínicas
        String tokenRecepcion = obtenerToken("recepcion", "Recepcion123*");
        mockMvc.perform(post("/api/atenciones")
                        .header("Authorization", "Bearer " + tokenRecepcion)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payloadAtencion))
                .andExpect(status().isForbidden());

        // Odontólogo sí puede registrar atención y la cita pasa a ATENDIDA
        String tokenOdontologo = obtenerToken("odontologo1", "Odonto123*");
        mockMvc.perform(post("/api/atenciones")
                        .header("Authorization", "Bearer " + tokenOdontologo)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payloadAtencion))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.diagnostico").value("Evaluación de rutina"));

        Cita citaActualizada = citaRepository.findById(citaProgramada.getId()).orElseThrow();
        assertEquals(EstadoCita.ATENDIDA, citaActualizada.getEstado());
    }
}
