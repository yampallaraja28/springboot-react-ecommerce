package com.ecommerce.shared.test;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;

import java.util.List;

/**
 * Utility class for making REST API calls in integration tests.
 * Wraps TestRestTemplate with convenient methods for common operations.
 */
public class RestApiTestClient {

    private final TestRestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    public RestApiTestClient(TestRestTemplate restTemplate, ObjectMapper objectMapper) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
    }

    /**
     * Perform a GET request and return the response entity
     */
    public <T> ResponseEntity<T> get(String url, Class<T> responseType) {
        return restTemplate.getForEntity(url, responseType);
    }

    /**
     * Perform a GET request and return a list response
     */
    public <T> ResponseEntity<List<T>> getList(String url, ParameterizedTypeReference<List<T>> responseType) {
        return restTemplate.exchange(url, HttpMethod.GET, null, responseType);
    }

    /**
     * Perform a POST request with a body
     */
    public <T, R> ResponseEntity<R> post(String url, T body, Class<R> responseType) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<T> request = new HttpEntity<>(body, headers);
        return restTemplate.postForEntity(url, request, responseType);
    }

    /**
     * Perform a PUT request with a body
     */
    public <T, R> ResponseEntity<R> put(String url, T body, Class<R> responseType) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<T> request = new HttpEntity<>(body, headers);
        return restTemplate.exchange(url, HttpMethod.PUT, request, responseType);
    }

    /**
     * Perform a DELETE request
     */
    public <T> ResponseEntity<T> delete(String url, Class<T> responseType) {
        return restTemplate.exchange(url, HttpMethod.DELETE, null, responseType);
    }

    /**
     * Perform a DELETE request without response body
     */
    public ResponseEntity<Void> delete(String url) {
        return restTemplate.exchange(url, HttpMethod.DELETE, null, Void.class);
    }

    /**
     * Check if a response is successful (2xx status code)
     */
    public boolean isSuccessful(ResponseEntity<?> response) {
        return response.getStatusCode().is2xxSuccessful();
    }

    /**
     * Get the underlying TestRestTemplate
     */
    public TestRestTemplate getRestTemplate() {
        return restTemplate;
    }
}
