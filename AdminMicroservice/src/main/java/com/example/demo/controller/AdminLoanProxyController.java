package com.example.demo.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.function.Supplier;

@RestController
@RequestMapping("/api/admin/loans")
public class AdminLoanProxyController {

    private final RestTemplate restTemplate;
    private final String loanServiceBaseUrl;

    public AdminLoanProxyController(
            RestTemplateBuilder restTemplateBuilder,
            @Value("${loan.service.base-url:http://localhost:8084}") String loanServiceBaseUrl) {
        this.restTemplate = restTemplateBuilder.build();
        this.loanServiceBaseUrl = loanServiceBaseUrl.replaceAll("/+$", "");
    }

    @GetMapping
    public ResponseEntity<Object> getAllLoans(HttpServletRequest request) {
        HttpHeaders headers = new HttpHeaders();
        String authorization = request.getHeader("Authorization");
        if (authorization != null) {
            headers.set("Authorization", authorization);
        }
        HttpEntity<Void> entity = new HttpEntity<>(headers);
        return forward(() -> restTemplate.exchange(
                loanServiceBaseUrl + "/api/loan/all", HttpMethod.GET, entity, Object.class));
    }

    @GetMapping("/{id}/audit")
    public ResponseEntity<Object> getLoanAudit(
            @PathVariable("id") Long id,
            HttpServletRequest request) {
        HttpHeaders headers = new HttpHeaders();
        String authorization = request.getHeader("Authorization");
        if (authorization != null) {
            headers.set("Authorization", authorization);
        }
        HttpEntity<Void> entity = new HttpEntity<>(headers);
        return forward(() -> restTemplate.exchange(
                loanServiceBaseUrl + "/api/loan/" + id + "/audit",
                HttpMethod.GET, entity, Object.class));
    }

    @PutMapping("/{id}/decision")
    public ResponseEntity<Object> decideLoan(
            @PathVariable("id") Long id,
            @RequestParam("status") String status,
            @RequestParam(value = "remarks", required = false) String remarks,
            HttpServletRequest request) {
        URI uriBuilder = UriComponentsBuilder
                .fromUriString(loanServiceBaseUrl + "/api/loan/{id}/decision")
                .queryParam("status", status)
                .queryParamIfPresent("remarks", java.util.Optional.ofNullable(remarks))
                .buildAndExpand(id)
                .encode()
                .toUri();
        HttpHeaders headers = new HttpHeaders();
        String authorization = request.getHeader("Authorization");
        if (authorization != null) {
            headers.set("Authorization", authorization);
        }
        HttpEntity<Void> entity = new HttpEntity<>(headers);
        return forward(() -> restTemplate.exchange(uriBuilder, HttpMethod.PUT, entity, Object.class));
    }

    private ResponseEntity<Object> forward(Supplier<ResponseEntity<Object>> request) {
        try {
            return request.get();
        } catch (HttpStatusCodeException exception) {
            return ResponseEntity.status(exception.getStatusCode())
                    .body(exception.getResponseBodyAsString());
        }
    }
}
