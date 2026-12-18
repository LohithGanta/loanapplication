package com.example.user.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.function.Supplier;

@RestController
@RequestMapping("/api/loan")
public class LoanProxyController {

    private final RestTemplate restTemplate;
    private final String loanServiceBaseUrl;

    public LoanProxyController(
            RestTemplateBuilder restTemplateBuilder,
            @Value("${loan.service.base-url:http://localhost:8084}") String loanServiceBaseUrl) {
        this.restTemplate = restTemplateBuilder.build();
        this.loanServiceBaseUrl = loanServiceBaseUrl.replaceAll("/+$", "");
    }

    @PostMapping("/check-eligibility")
    public ResponseEntity<Object> checkEligibility(@RequestBody Object request) {
        return forward(() -> restTemplate.postForEntity(
                loanServiceBaseUrl + "/api/loan/check-eligibility", request, Object.class));
    }

    @PostMapping("/apply")
    public ResponseEntity<Object> applyForLoan(
            @RequestBody Object request,
            HttpServletRequest incomingRequest) {
        HttpHeaders headers = forwardedHeaders(incomingRequest);
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Object> entity = new HttpEntity<>(request, headers);
        return forward(() -> restTemplate.exchange(
                loanServiceBaseUrl + "/api/loan/apply", HttpMethod.POST, entity, Object.class));
    }

    @GetMapping("/calculate-emi")
    public ResponseEntity<Object> calculateEmi(
            @RequestParam("principal") double principal,
            @RequestParam("rate") double rate,
            @RequestParam("months") int months) {
        URI uri = UriComponentsBuilder
                .fromUriString(loanServiceBaseUrl + "/api/loan/calculate-emi")
                .queryParam("principal", principal)
                .queryParam("rate", rate)
                .queryParam("months", months)
                .build()
                .encode()
                .toUri();
        return forward(() -> restTemplate.getForEntity(uri, Object.class));
    }

    @GetMapping("/history")
    public ResponseEntity<Object> loanHistory(HttpServletRequest incomingRequest) {
        HttpEntity<Void> entity = new HttpEntity<>(forwardedHeaders(incomingRequest));
        return forward(() -> restTemplate.exchange(
                loanServiceBaseUrl + "/api/loan/history", HttpMethod.GET, entity, Object.class));
    }

    private HttpHeaders forwardedHeaders(HttpServletRequest request) {
        HttpHeaders headers = new HttpHeaders();
        String authorization = request.getHeader("Authorization");
        if (authorization != null) {
            headers.set("Authorization", authorization);
        }
        return headers;
    }

    private ResponseEntity<Object> forward(Supplier<ResponseEntity<Object>> request) {
        try {
            return request.get();
        } catch (HttpStatusCodeException exception) {
            return ResponseEntity.status(exception.getStatusCode())
                    .body(exception.getResponseBodyAsString());
        } catch (ResourceAccessException exception) {
            return ResponseEntity.status(503)
                    .body("Loan service is temporarily unavailable");
        }
    }
}
