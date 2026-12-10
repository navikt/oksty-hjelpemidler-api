package no.navn.oebs.hjelpemiddel.api.logging;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import no.navn.oebs.hjelpemiddel.api.repository.KallLoggJpaRepository;
import no.navn.oebs.hjelpemiddel.api.repository.entity.KallLogg;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class HttpLoggingFilterTest {

    @Test
    void doFilter_shouldMaskAuthorizationOnlyInKallLogg() throws ServletException, IOException {
        KallLoggJpaRepository repository = mock(KallLoggJpaRepository.class);
        HttpLoggingFilter filter = new HttpLoggingFilter(repository, new OebsResponseHolder());
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/bruker");
        request.setServletPath("/api/bruker");
        request.addHeader("aUtHoRiZaTiOn", "Bearer test-value");
        request.addHeader("Accept", "application/json");

        filter.doFilter(request, new MockHttpServletResponse(), (forwardedRequest, response) ->
                assertEquals("Bearer test-value", ((HttpServletRequest) forwardedRequest).getHeader("Authorization")));

        ArgumentCaptor<KallLogg> captor = ArgumentCaptor.forClass(KallLogg.class);
        verify(repository).save(captor.capture());
        assertEquals("GET /api/bruker\naUtHoRiZaTiOn: Bearer [MASKERT]\nAccept: application/json\n",
                captor.getValue().getRequest());
    }
}
