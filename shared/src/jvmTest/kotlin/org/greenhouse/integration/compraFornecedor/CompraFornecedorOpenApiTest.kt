package org.greenhouse.integration.compraFornecedor

import org.greenhouse.GreenhouseApplication
import org.greenhouse.integration.security.SpringBootWebTest
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import kotlin.test.Test
import kotlin.test.assertContains

@SpringBootTest(
    classes = [GreenhouseApplication::class],
    properties = [
        "jwt.secret=test-only-jwt-secret-for-compra-fornecedor-openapi-0000000000000000",
        "spring.autoconfigure.exclude=" +
            "org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration," +
            "org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration," +
            "org.springframework.boot.autoconfigure.flyway.FlywayAutoConfiguration," +
            "org.springframework.boot.autoconfigure.data.jpa.JpaRepositoriesAutoConfiguration",
    ],
)
@AutoConfigureMockMvc
class CompraFornecedorOpenApiTest : SpringBootWebTest() {
    @Autowired
    private lateinit var mockMvc: MockMvc

    @Test
    fun `documentacao da compra e publica e a operacao exige token`() {
        val specification =
            mockMvc
                .perform(get("/api/openapi.yaml"))
                .andExpect(status().isOk)
                .andReturn()
                .response.contentAsString
        assertContains(specification, "./openapi/compra-fornecedor.yml#/paths/~1compra-fornecedor")

        val fragment =
            mockMvc
                .perform(get("/api/openapi/compra-fornecedor.yml"))
                .andExpect(status().isOk)
                .andReturn()
                .response.contentAsString
        assertContains(fragment, "/compra-fornecedor/{id}/status:")

        mockMvc
            .perform(get("/api/compra-fornecedor"))
            .andExpect(status().isUnauthorized)
    }
}
