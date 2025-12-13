package com.mwu.autoConfig.demo.restTemplate;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.util.StreamUtils;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

public class LastNLinesResponseInterceptor implements ClientHttpRequestInterceptor {

    private final int n;

    public LastNLinesResponseInterceptor(int n) {
        this.n = n;
    }

    @Override
    public ClientHttpResponse intercept(org.springframework.http.HttpRequest request, byte[] body, ClientHttpRequestExecution execution) throws IOException {
        ClientHttpResponse original = execution.execute(request, body);
        byte[] raw = StreamUtils.copyToByteArray(original.getBody());
        Charset charset = getCharset(original.getHeaders());
        String text = new String(raw, charset);
        String last = lastNLines(text, n);
        byte[] newRaw = last.getBytes(charset);
        return new ModifiedClientHttpResponse(original, newRaw);
    }

    private Charset getCharset(HttpHeaders headers) {
        if (headers != null && headers.getContentType() != null && headers.getContentType().getCharset() != null) {
            return headers.getContentType().getCharset();
        }
        return StandardCharsets.UTF_8;
    }

    private String lastNLines(String text, int n) {
        if (text == null || text.isEmpty()) return "";
        String[] lines = text.split("\\R");
        int start = Math.max(0, lines.length - n);
        return String.join("\n", java.util.Arrays.copyOfRange(lines, start, lines.length));
    }

    private static class ModifiedClientHttpResponse implements ClientHttpResponse {
        private final ClientHttpResponse delegate;
        private final byte[] body;
        private final HttpHeaders headers;

        ModifiedClientHttpResponse(ClientHttpResponse delegate, byte[] body) {
            this.delegate = delegate;
            this.body = body;
            this.headers = new HttpHeaders();
            if (delegate.getHeaders() != null) {
                this.headers.putAll(delegate.getHeaders());
            }
            this.headers.setContentLength(body.length);
        }

        @Override
        public HttpStatusCode getStatusCode() throws IOException {
            return delegate.getStatusCode();
        }

        /**
         * Deprecated in Spring 6.0; implemented to satisfy the interface.
         * Uses the preferred getStatusCode().value() method for consistency.
         */
        @Deprecated
        @Override
        @SuppressWarnings("deprecation")
        public int getRawStatusCode() throws IOException {
            return getStatusCode().value();
        }

        @Override
        public String getStatusText() throws IOException {
            return delegate.getStatusText();
        }

        @Override
        public void close() {
            delegate.close();
        }

        @Override
        public java.io.InputStream getBody() {
            return new ByteArrayInputStream(body);
        }

        @Override
        public HttpHeaders getHeaders() {
            return headers;
        }
    }
}
