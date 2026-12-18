package no.nav.klage.kant.config

import io.kotest.matchers.shouldBe
import io.opentelemetry.api.trace.Span
import io.opentelemetry.api.trace.SpanContext
import io.opentelemetry.api.trace.TraceFlags
import io.opentelemetry.api.trace.TraceState
import org.junit.jupiter.api.Test
import org.springframework.http.HttpStatus
import org.springframework.http.ProblemDetail
import org.springframework.http.server.ServletServerHttpRequest
import org.springframework.mock.web.MockHttpServletRequest
import java.net.URI

class TraceIdInstanceInterceptorTest {
    private val interceptor = TraceIdInstanceInterceptor()
    private val request = ServletServerHttpRequest(MockHttpServletRequest("POST", "/registreringer/123/ferdigstill"))

    @Test
    fun `sets instance to trace id urn when a trace is active`() {
        val traceId = "4bf92f3577b34da6a3ce929d0e0e4736"
        val spanContext =
            SpanContext.create(
                traceId,
                "00f067aa0ba902b7",
                TraceFlags.getSampled(),
                TraceState.getDefault(),
            )
        val detail = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST)

        Span.wrap(spanContext).makeCurrent().use {
            interceptor.handleError(detail = detail, errorResponse = null, request = request)
        }

        detail.instance shouldBe URI("urn:trace:$traceId")
    }

    @Test
    fun `falls back to request path when no trace is active`() {
        val detail = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST)

        interceptor.handleError(detail = detail, errorResponse = null, request = request)

        detail.instance shouldBe URI("/registreringer/123/ferdigstill")
    }

    @Test
    fun `keeps instance set by the handler`() {
        val detail = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST).apply { instance = URI("/custom") }

        interceptor.handleError(detail = detail, errorResponse = null, request = request)

        detail.instance shouldBe URI("/custom")
    }
}
