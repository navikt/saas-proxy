package no.nav.saas.proxy

import org.http4k.core.Method
import org.http4k.core.Request
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class MetricsTest {
    @Test
    fun `only redirect calls are counted by ingress and masked path`() {
        val ingress = "https://only-redirect.example"
        val path = Metrics.mask("api/items/12345")
        val counter = Metrics.onlyRedirectCalls.labels(ingress, path)
        val before = counter.get()

        Metrics.onlyRedirectCalls.labels(ingress, Metrics.mask("api/items/12345")).inc()
        Metrics.onlyRedirectCalls.labels(ingress, Metrics.mask("api/items/67890")).inc()

        val response = Metrics.metricsHttpHandler(Request(Method.GET, "/internal/metrics"))

        assertEquals(before + 2.0, counter.get())
        assertTrue(
            response.bodyString().contains("only_redirect_calls_total{ingress=\"$ingress\",path=\"api/items/{id}\""),
            response.bodyString(),
        )
    }
}
