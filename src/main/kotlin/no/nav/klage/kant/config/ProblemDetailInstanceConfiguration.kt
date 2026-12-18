package no.nav.klage.kant.config

import io.opentelemetry.api.trace.Span
import org.springframework.context.annotation.Configuration
import org.springframework.http.HttpRequest
import org.springframework.http.ProblemDetail
import org.springframework.web.ErrorResponse
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer
import java.net.URI

@Configuration
class ProblemDetailInstanceConfiguration : WebMvcConfigurer {
    override fun addErrorResponseInterceptors(interceptors: MutableList<ErrorResponse.Interceptor>) {
        interceptors.add(TraceIdInstanceInterceptor())
    }
}

/**
 * Spring Framework 7.1 no longer sets ProblemDetail.instance, but our frontends require it.
 * Uses the trace id, which identifies this occurrence of the problem as RFC 9457 intends.
 * Falls back to the request path when there is no active trace, e.g. when running locally.
 */
class TraceIdInstanceInterceptor : ErrorResponse.Interceptor {
    override fun handleError(
        detail: ProblemDetail,
        errorResponse: ErrorResponse?,
    ) = Unit

    override fun handleError(
        detail: ProblemDetail,
        errorResponse: ErrorResponse?,
        request: HttpRequest,
    ) {
        if (detail.instance != null) {
            return
        }

        val spanContext = Span.current().spanContext
        detail.instance =
            if (spanContext.isValid) {
                URI.create("urn:trace:${spanContext.traceId}")
            } else {
                URI.create(request.uri.rawPath)
            }
    }
}
