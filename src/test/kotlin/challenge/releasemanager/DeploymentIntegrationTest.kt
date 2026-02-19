package challenge.releasemanager

import challenge.releasemanager.jooq.tables.references.DEPLOYMENTS
import org.jooq.DSLContext
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.post
import org.springframework.test.web.servlet.result.StatusResultMatchersDsl

@SpringBootTest
@AutoConfigureMockMvc
class DeploymentIntegrationTest {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @Autowired
    private lateinit var dsl: DSLContext

    @BeforeEach
    fun clearDatabase() {
        dsl.truncate(DEPLOYMENTS).restartIdentity().execute()
    }

    @Test
    fun `full deployment flow, should return correct system versions and snapshots`() {
        reportDeploymentAndAssertAssignedSystemVersion("Service A", 1, 1)
        reportDeploymentAndAssertAssignedSystemVersion("Service B", 1, 2)
        reportDeploymentAndAssertAssignedSystemVersion("Service A", 2, 3)
        reportDeploymentAndAssertAssignedSystemVersion("Service B", 1, 3)

        assertServicesForSystemVersionQuery(1, listOf("Service A" to 1))
        assertServicesForSystemVersionQuery(2, listOf("Service A" to 1, "Service B" to 1))
        assertServicesForSystemVersionQuery(3, listOf("Service A" to 2, "Service B" to 1))
    }

    @Test
    fun `toggle versions, should return correct system versions and snapshots`() {
        reportDeploymentAndAssertAssignedSystemVersion("Service A", 1, 1)
        reportDeploymentAndAssertAssignedSystemVersion("Service A", 2, 2)
        reportDeploymentAndAssertAssignedSystemVersion("Service A", 1, 3)
    }

    @Test
    fun `too small to deploy version, should be bad request`() {
        reportDeploymentAndAssertHttpStatusCode("Service A", "0", StatusResultMatchersDsl::isBadRequest)
    }

    @Test
    fun `not integer to deploy version, should be bad request`() {
        reportDeploymentAndAssertHttpStatusCode("Service A", "a", StatusResultMatchersDsl::isBadRequest)
    }

    @Test
    fun `empty service name, should be bad request`() {
        reportDeploymentAndAssertHttpStatusCode("", "1", StatusResultMatchersDsl::isBadRequest)
    }

    @Test
    fun `too small system version query, should be bad request`() {
        assertHttpStatusCodeForSystemVersionQuery("0", StatusResultMatchersDsl::isBadRequest)
    }

    @Test
    fun `too big system version query, should be bad request`() {
        assertHttpStatusCodeForSystemVersionQuery("1", StatusResultMatchersDsl::isNotFound)
    }

    @Test
    fun `system version not integer query, should be bad request`() {
        assertHttpStatusCodeForSystemVersionQuery("a", StatusResultMatchersDsl::isBadRequest)
    }

    private fun reportDeploymentAndAssertAssignedSystemVersion(
        serviceName: String,
        serviceVersion: Long,
        expectedSystemVersion: Long
    ) {
        mockMvc.post("/api/v1/deploy") {
            contentType = MediaType.APPLICATION_JSON
            content = """
            {
              "name": "$serviceName",
              "version": $serviceVersion
            }
        """.trimIndent()
        }.andExpect {
            status { isOk() }
            content { string(expectedSystemVersion.toString()) }
        }
    }

    private fun reportDeploymentAndAssertHttpStatusCode(
        serviceName: String,
        serviceVersion: String,
        expectedStatus: (StatusResultMatchersDsl) -> Unit
    ) {
        mockMvc.post("/api/v1/deploy") {
            contentType = MediaType.APPLICATION_JSON
            content = """
            {
              "name": "$serviceName",
              "version": $serviceVersion
            }
        """.trimIndent()
        }.andExpect {
            status { expectedStatus(this) }
        }
    }

    private fun assertServicesForSystemVersionQuery(
        systemVersion: Long,
        expectedServices: List<Pair<String, Long>>
    ) {
        mockMvc.get("/api/v1/services") {
            param("systemVersion", systemVersion.toString())
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isOk() }
            jsonPath("$.length()") { value(expectedServices.size) }

            // Loop over expected services and assert name/version
            expectedServices.forEachIndexed { index, (name, version) ->
                jsonPath("$[$index].name") { value(name) }
                jsonPath("$[$index].version") { value(version) }
            }
        }
    }

    private fun assertHttpStatusCodeForSystemVersionQuery(
        systemVersion: String,
        expectedStatus: (StatusResultMatchersDsl) -> Unit
    ) {
        mockMvc.get("/api/v1/services") {
            param("systemVersion", systemVersion)
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { expectedStatus(this) }
        }
    }
}
