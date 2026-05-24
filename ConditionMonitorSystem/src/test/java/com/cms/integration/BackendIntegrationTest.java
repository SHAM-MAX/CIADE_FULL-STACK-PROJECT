package com.cms.integration;

import static org.hamcrest.Matchers.hasItems;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Testcontainers(disabledWithoutDocker = true)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class BackendIntegrationTest {

    private static final String TEST_SECRET = "test-jwt-secret-with-at-least-32-bytes";

    @Container
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("cms_test")
            .withUsername("cms")
            .withPassword("cms");

    @DynamicPropertySource
    static void postgresProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
    }

    @Autowired
    MockMvc mockMvc;

    @Autowired
    JdbcTemplate jdbcTemplate;

    private String adminToken;
    private String operatorToken;
    private Long machineId;

    @BeforeEach
    void setUp() {
        jdbcTemplate.update("DELETE FROM monitoring.sensor_data");
        jdbcTemplate.update("DELETE FROM monitoring.predictions");
        jdbcTemplate.update("DELETE FROM monitoring.user_roles");
        jdbcTemplate.update("DELETE FROM monitoring.users");
        jdbcTemplate.update("DELETE FROM monitoring.machines");

        createUser("admin", "admin-password", "admin@test.local", "ADMIN");
        createUser("operator", "operator-password", "operator@test.local", "OPERATOR");

        adminToken = token("admin", List.of("ADMIN"), Instant.now().plus(Duration.ofHours(1)));
        operatorToken = token("operator", List.of("OPERATOR"), Instant.now().plus(Duration.ofHours(1)));

        machineId = jdbcTemplate.queryForObject("""
                INSERT INTO monitoring.machines
                    (code, name, location, rpm_rated, temperature_limit, vibration_limit, status)
                VALUES
                    ('MCH-001', 'Pump 1', 'Line A', 1800, 90.0, 7.5, 'OPTIMAL')
                RETURNING id
                """, Long.class);
    }

    @Test
    void authenticationFlowReturnsStandardWrapperAndJwt() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "admin",
                                  "password": "admin-password"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Login successful"))
                .andExpect(jsonPath("$.data.accessToken", notNullValue()))
                .andExpect(jsonPath("$.data.roles", hasItems("ADMIN")))
                .andExpect(jsonPath("$.timestamp", notNullValue()));
    }

    @Test
    void protectedEndpointRequiresJwt() throws Exception {
        mockMvc.perform(get("/api/machines"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Unauthorized"))
                .andExpect(jsonPath("$.timestamp", notNullValue()));
    }

    @Test
    void invalidJwtReturnsUnauthorizedWrapper() throws Exception {
        mockMvc.perform(get("/api/machines")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer invalid.jwt.value"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Unauthorized"))
                .andExpect(jsonPath("$.data").doesNotExist())
                .andExpect(jsonPath("$.timestamp", notNullValue()));
    }

    @Test
    void expiredJwtReturnsUnauthorizedWrapper() throws Exception {
        String expiredToken = Jwts.builder()
                .setSubject("admin")
                .claim("roles", List.of("ADMIN"))
                .setIssuedAt(Date.from(Instant.now().minus(Duration.ofHours(2))))
                .setExpiration(Date.from(Instant.now().minus(Duration.ofHours(1))))
                .signWith(Keys.hmacShaKeyFor(TEST_SECRET.getBytes()), SignatureAlgorithm.HS256)
                .compact();

        mockMvc.perform(get("/api/machines")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + expiredToken))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Unauthorized"));
    }

    @Test
    void rbacForbidsOperatorFromAdminEndpoint() throws Exception {
        mockMvc.perform(get("/api/employees")
                        .header(HttpHeaders.AUTHORIZATION, bearer(operatorToken)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Access denied"))
                .andExpect(jsonPath("$.timestamp", notNullValue()));
    }

    @Test
    void rbacAllowsAdminEndpointForAdmin() throws Exception {
        mockMvc.perform(get("/api/employees")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].username", notNullValue()))
                .andExpect(jsonPath("$.timestamp", notNullValue()));
    }

    @Test
    void machineCrudUsesStandardWrappersAndPagination() throws Exception {
        MvcResult created = mockMvc.perform(post("/api/machines")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(machineRequest("MCH-002", "Compressor 2")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Machine created"))
                .andExpect(jsonPath("$.data.id", notNullValue()))
                .andExpect(jsonPath("$.timestamp", notNullValue()))
                .andReturn();

        String createdId = JsonField.extract(created, "data.id");

        mockMvc.perform(get("/api/machines?page=0&size=10")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.content", notNullValue()))
                .andExpect(jsonPath("$.data.page").value(0))
                .andExpect(jsonPath("$.data.size").value(10))
                .andExpect(jsonPath("$.data.totalElements", notNullValue()))
                .andExpect(jsonPath("$.data.totalPages", notNullValue()))
                .andExpect(jsonPath("$.data.last", notNullValue()));

        mockMvc.perform(get("/api/machines/" + createdId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(operatorToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.code").value("MCH-002"));

        mockMvc.perform(put("/api/machines/" + createdId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(machineRequest("MCH-002", "Compressor 2 Updated")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Machine updated"))
                .andExpect(jsonPath("$.data.name").value("Compressor 2 Updated"));

        mockMvc.perform(delete("/api/machines/" + createdId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Machine deleted"));
    }

    @Test
    void validationErrorResponseUsesStandardWrapper() throws Exception {
        mockMvc.perform(post("/api/machines")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "code": "",
                                  "name": "",
                                  "rpmRated": -1,
                                  "temperatureLimit": -1,
                                  "vibrationLimit": -1
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.data.code", notNullValue()))
                .andExpect(jsonPath("$.data.name", notNullValue()))
                .andExpect(jsonPath("$.data.rpmRated", notNullValue()))
                .andExpect(jsonPath("$.timestamp", notNullValue()));
    }

    @Test
    void predictionApisGenerateAndReturnDtosInWrapper() throws Exception {
        jdbcTemplate.update("""
                INSERT INTO monitoring.sensor_data
                    (machine_id, temperature, vibration, rpm)
                VALUES
                    (?, 70.0, 4.0, 1400)
                """, machineId);

        mockMvc.perform(post("/api/predictions/machine/" + machineId + "/generate")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Prediction generated"));

        mockMvc.perform(get("/api/predictions/machine/" + machineId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(operatorToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].machineId").value(machineId))
                .andExpect(jsonPath("$.data[0].predictedStatus", notNullValue()))
                .andExpect(jsonPath("$.data[0].confidence", notNullValue()))
                .andExpect(jsonPath("$.timestamp", notNullValue()));
    }

    @Test
    void actuatorHealthIsAvailableForReadiness() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    void flywayMigrationsExecutedInPostgresTestEnvironment() throws Exception {
        mockMvc.perform(get("/api/machines")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(header().doesNotExist("Set-Cookie"))
                .andExpect(jsonPath("$.success").value(true));
    }

    private void createUser(String username, String password, String email, String roleName) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(12);
        Long userId = jdbcTemplate.queryForObject("""
                INSERT INTO monitoring.users
                    (username, name, email, password)
                VALUES
                    (?, ?, ?, ?)
                RETURNING id
                """, Long.class, username, username, email, encoder.encode(password));
        jdbcTemplate.update("""
                INSERT INTO monitoring.user_roles (user_id, role_id)
                SELECT ?, id FROM monitoring.roles WHERE name = ?
                """, userId, roleName);
    }

    private String bearer(String token) {
        return "Bearer " + token;
    }

    private String token(String username, List<String> roles, Instant expiresAt) {
        return Jwts.builder()
                .setSubject(username)
                .claim("roles", roles)
                .setIssuedAt(Date.from(Instant.now()))
                .setExpiration(Date.from(expiresAt))
                .signWith(Keys.hmacShaKeyFor(TEST_SECRET.getBytes()), SignatureAlgorithm.HS256)
                .compact();
    }

    private String machineRequest(String code, String name) {
        return """
                {
                  "code": "%s",
                  "name": "%s",
                  "location": "Line B",
                  "rpmRated": 1750,
                  "temperatureLimit": 85.0,
                  "vibrationLimit": 6.5
                }
                """.formatted(code, name);
    }

    private static final class JsonField {
        private JsonField() {
        }

        static String extract(MvcResult result, String dottedPath) throws Exception {
            String json = result.getResponse().getContentAsString();
            Object value = com.jayway.jsonpath.JsonPath.read(json, "$." + dottedPath);
            return String.valueOf(value);
        }
    }
}
