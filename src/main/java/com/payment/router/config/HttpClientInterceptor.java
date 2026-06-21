package com.payment.router.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.stream.Collectors;

/**
 * HTTP Client Interceptor for logging API requests and responses
 * 
 * Features:
 * - Logs all outgoing HTTP requests
 * - Logs response status and headers
 * - Captures response body for debugging
 * - Measures request execution time
 */
@Slf4j
public class HttpClientInterceptor implements ClientHttpRequestInterceptor {

    @Override
    public ClientHttpResponse intercept(HttpRequest request, byte[] body, ClientHttpRequestExecution execution) 
            throws IOException {
        
        long startTime = System.currentTimeMillis();
        
        // Log request
        logRequest(request, body);
        
        // Execute request
        ClientHttpResponse response = execution.execute(request, body);
        
        // Log response
        long executionTime = System.currentTimeMillis() - startTime;
        logResponse(response, executionTime);
        
        return response;
    }

    /**
     * Log HTTP request details
     */
    private void logRequest(HttpRequest request, byte[] body) {
        try {
            StringBuilder sb = new StringBuilder();
            sb.append("\n=== HTTP REQUEST ===\n");
            sb.append("Method: ").append(request.getMethod()).append("\n");
            sb.append("URI: ").append(request.getURI()).append("\n");
            sb.append("Headers: ").append(request.getHeaders()).append("\n");
            
            if (body != null && body.length > 0) {
                String bodyStr = new String(body, StandardCharsets.UTF_8);
                sb.append("Body: ").append(bodyStr).append("\n");
            }
            
            log.debug(sb.toString());
        } catch (Exception e) {
            log.debug("Error logging request", e);
        }
    }

    /**
     * Log HTTP response details
     */
    private void logResponse(ClientHttpResponse response, long executionTime) {
        try {
            StringBuilder sb = new StringBuilder();
            sb.append("\n=== HTTP RESPONSE ===\n");
            sb.append("Status Code: ").append(response.getStatusCode()).append("\n");
            sb.append("Status Text: ").append(response.getStatusText()).append("\n");
            sb.append("Headers: ").append(response.getHeaders()).append("\n");
            sb.append("Execution Time: ").append(executionTime).append("ms\n");
            
            // Try to read response body (if not already consumed)
            try {
                String responseBody = readResponseBody(response);
                if (responseBody != null && !responseBody.isEmpty()) {
                    // Truncate large responses
                    String displayBody = responseBody.length() > 1000 ? 
                            responseBody.substring(0, 1000) + "..." : 
                            responseBody;
                    sb.append("Body: ").append(displayBody).append("\n");
                }
            } catch (Exception e) {
                sb.append("Body: <Unable to read>\n");
            }
            
            log.debug(sb.toString());
        } catch (Exception e) {
            log.debug("Error logging response", e);
        }
    }

    /**
     * Read response body
     */
    private String readResponseBody(ClientHttpResponse response) throws IOException {
        if (response.getBody() != null) {
            BufferedReader reader = new BufferedReader(new InputStreamReader(
                    response.getBody(), StandardCharsets.UTF_8));
            return reader.lines().collect(Collectors.joining("\n"));
        }
        return null;
    }
}

