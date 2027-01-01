package cz.anikoto.tv;

import org.jsoup.HttpStatusException;
import org.junit.Test;

import javax.net.ssl.SSLHandshakeException;
import java.net.SocketException;
import java.net.SocketTimeoutException;
import java.security.cert.CertificateException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

public class TvCatalogRetryTest {
    private long deadline() {
        return System.nanoTime() + TimeUnit.SECONDS.toNanos(8);
    }

    @Test public void retriesResetAndTimeoutBeforeServingCatalog() throws Exception {
        AtomicInteger attempts = new AtomicInteger();
        String page = TvCatalog.retryGet(() -> {
            int attempt = attempts.incrementAndGet();
            if (attempt == 1) throw new SocketException("Connection reset");
            if (attempt == 2) throw new SocketTimeoutException("Connect timed out");
            return "catalog";
        }, deadline());

        assertEquals("catalog", page);
        assertEquals(3, attempts.get());
    }

    @Test public void limitsRetriesWhenTheServerStaysUnavailable() {
        AtomicInteger attempts = new AtomicInteger();
        assertThrows(HttpStatusException.class, () -> TvCatalog.retryGet(() -> {
            attempts.incrementAndGet();
            throw new HttpStatusException("Service unavailable", 503, TvCatalog.HOME);
        }, deadline()));
        assertEquals(3, attempts.get());
    }

    @Test public void leavesRateLimitsAndCertificateErrorsAlone() {
        AtomicInteger attempts = new AtomicInteger();
        assertThrows(HttpStatusException.class, () -> TvCatalog.retryGet(() -> {
            attempts.incrementAndGet();
            throw new HttpStatusException("Too many requests", 429, TvCatalog.HOME);
        }, deadline()));

        SSLHandshakeException certificateFailure = new SSLHandshakeException("Untrusted certificate");
        certificateFailure.initCause(new CertificateException("Invalid chain", new SocketException()));
        assertThrows(SSLHandshakeException.class, () -> TvCatalog.retryGet(() -> {
            attempts.incrementAndGet();
            throw certificateFailure;
        }, deadline()));
        assertEquals(2, attempts.get());
    }

    @Test public void doesNotStartAnotherRequestPastTheDeadline() {
        AtomicInteger attempts = new AtomicInteger();
        assertThrows(SocketTimeoutException.class, () -> TvCatalog.retryGet(() -> {
            attempts.incrementAndGet();
            throw new SocketTimeoutException();
        }, System.nanoTime()));
        assertEquals(1, attempts.get());
    }
}
