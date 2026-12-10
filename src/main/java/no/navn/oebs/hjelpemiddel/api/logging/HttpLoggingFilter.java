package no.navn.oebs.hjelpemiddel.api.logging;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import no.navn.oebs.hjelpemiddel.api.repository.KallLoggJpaRepository;
import no.navn.oebs.hjelpemiddel.api.repository.entity.KallLogg;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;
import org.springframework.web.util.WebUtils;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@Component
@Order(2)
@AllArgsConstructor
public class HttpLoggingFilter extends OncePerRequestFilter {

	private static final String CORRELATION_ID_HEADER = "x-correlation-id";
	private static final String NULL_CORRELATION_ID = "null";

	private final KallLoggJpaRepository kallLoggJpaRepository;
	private final OebsResponseHolder oebsResponseHolder;

	@Override
	protected boolean shouldNotFilter(HttpServletRequest request) {
		return !request.getServletPath().contains("/bruker");
	}

	private String getCorrelationId(HttpServletRequest request) {
		String correlationId = normalize(request.getHeader(CORRELATION_ID_HEADER));
		if (correlationId == null) {
			return NULL_CORRELATION_ID;
		}
		try {
			UUID.fromString(correlationId);
			return correlationId;
		} catch (IllegalArgumentException e) {
			return NULL_CORRELATION_ID;
		}
	}

	private String normalize(String value) {
		if (value == null) {
			return null;
		}
		String trimmed = value.trim();
		return trimmed.isEmpty() ? null : trimmed;
	}

	@Override
    public void doFilterInternal(@NotNull HttpServletRequest request, @NotNull HttpServletResponse response, @NotNull FilterChain filterChain)
			throws ServletException, IOException {

		long startTime = System.currentTimeMillis();

		HttpServletRequest requestToUse = request;
		if (!(request instanceof ContentCachingRequestWrapper)) {
			requestToUse = new ContentCachingRequestWrapper(request, 10);
		}

		HttpServletResponse responseToUse = response;
		if (!(response instanceof ContentCachingResponseWrapper)) {
			responseToUse = new ContentCachingResponseWrapper(response);
		}

		try {
			filterChain.doFilter(requestToUse, responseToUse);
		} finally {
			String formattedRequest = formatRequest(requestToUse);
			String formattedResponse = formatResponse(responseToUse);

			//Retrieve raw response from oebs to logg table
			List<String> rawResponseOebs = oebsResponseHolder.get();
			String responseOebs = rawResponseOebs != null
					? String.join(",", rawResponseOebs)
					: null;
			oebsResponseHolder.clear();

			long endTime = System.currentTimeMillis();

			KallLogg kallLogg = KallLogg.builder() //
					.korrelasjonId(getCorrelationId(request)) //
					.tidspunkt(LocalDateTime.now()) //
					.type(KallLogg.TYPE_REST) //
					.kallRetning(KallLogg.RETNING_INN) //
					.method(requestToUse.getMethod()) //
					.operation(requestToUse.getRequestURI()) //
					.status(responseToUse.getStatus()) //
					.kalltid(endTime - startTime) //
					.request(formattedRequest) //
					.response(formattedResponse) //
					.responseOebs(responseOebs) //
					.logginfo(requestToUse.getParameter("system"))
					.build();

			saveKallLogg(kallLogg);
		}
	}

	private String formatRequest(HttpServletRequest request) {
		StringBuilder builder = new StringBuilder();
		formatMethodAndRequestURI(builder, request);
		formatHeaders(builder, getHeaders(request));
		formatBody(builder, request);

		return builder.toString();
	}

	private void formatMethodAndRequestURI(StringBuilder builder, HttpServletRequest request) {
		builder.append(request.getMethod()).append(' ').append(request.getRequestURI());

		String queryString = request.getQueryString();
		if (queryString != null) {
			builder.append('?').append(queryString);
		}

		builder.append('\n');
	}

	private HttpHeaders getHeaders(HttpServletRequest request) {
		HttpHeaders headers = new HttpHeaders();

		for (String headerName : Collections.list(request.getHeaderNames())) {
			if (HttpHeaders.AUTHORIZATION.equalsIgnoreCase(headerName)) {
				headers.add(headerName, "Bearer [MASKERT]");
			} else {
				headers.addAll(headerName, Collections.list(request.getHeaders(headerName)));
			}
		}
		return headers;
	}

	private void formatBody(StringBuilder builder, HttpServletRequest request) {
		ContentCachingRequestWrapper wrappedRequest = WebUtils.getNativeRequest(request, ContentCachingRequestWrapper.class);
		if (wrappedRequest == null) {
			return;
		}

		byte[] buf = wrappedRequest.getContentAsByteArray();
		if (buf.length > 0) {
			String payload;
			payload = new String(buf, StandardCharsets.UTF_8);
			builder.append(payload);
		}
	}

	private String formatResponse(HttpServletResponse response) {
		StringBuilder builder = new StringBuilder();
		formatStatus(builder, response);
		formatHeaders(builder, getHeaders(response));
		formatBody(builder, response);

		return builder.toString();
	}

	private void formatStatus(StringBuilder builder, HttpServletResponse response) {
		HttpStatus httpStatus = HttpStatus.valueOf(response.getStatus());
		builder.append("HTTP ").append(httpStatus.value()).append(' ').append(httpStatus.getReasonPhrase()).append('\n');
	}

	private HttpHeaders getHeaders(HttpServletResponse response) {
		HttpHeaders headers = new HttpHeaders();

		for (String headerName : response.getHeaderNames()) {
			headers.addAll(headerName, new ArrayList<>(response.getHeaders(headerName)));
		}
		return headers;
	}

	private void formatBody(StringBuilder builder, HttpServletResponse response) {
		ContentCachingResponseWrapper wrappedResponse = WebUtils.getNativeResponse(response,
				ContentCachingResponseWrapper.class);
		if (wrappedResponse == null) {
			return;
		}

		byte[] buf = wrappedResponse.getContentAsByteArray();
		if (buf.length > 0) {
			String payload;

			try {
				payload = new String(buf, StandardCharsets.UTF_8);

				// Viktig! Ellers blir det ingen responsdata igjen å returnere til konsumenten...
				wrappedResponse.copyBodyToResponse();
			} catch (IOException e) {
				payload = "[unknown]";
			}

			builder.append(payload);
		}
	}

	private void formatHeaders(StringBuilder builder, HttpHeaders headers) {
		for (Map.Entry<String, List<String>> entry : headers.headerSet()) {
			builder.append(entry.getKey()).append(": ");

			List<String> values = entry.getValue();

			for (int i = 0; i < values.size(); i++) {
				if (i > 0) {
					builder.append(", ");
				}
				builder.append(values.get(i));
			}
			builder.append('\n');
		}
	}

	private void saveKallLogg(KallLogg kallLogg) {
		try {
			kallLoggJpaRepository.save(kallLogg);
		} catch (Exception e) {
			log.error("Feil ved logging av API-kalloggdata til databasen; feilmelding=" + e.getMessage(), e);
		}
	}
}
