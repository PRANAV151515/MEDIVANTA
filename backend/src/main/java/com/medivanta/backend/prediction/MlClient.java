package com.medivanta.backend.prediction;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.util.Map;

@Component
public class MlClient {

    private final RestClient restClient;

    public MlClient(@Value("${app.ml.base-url}") String baseUrl,
                    @Value("${app.ml.timeout-seconds}") long timeoutSeconds) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(timeoutSeconds));
        factory.setReadTimeout(Duration.ofSeconds(timeoutSeconds));

        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(factory)
                .build();
    }

    public HeartRiskResponse predictHeart(HeartRiskRequest request) {
        return post("/predict/heart", request);
    }

    public HeartRiskResponse predictDiabetes(DiabetesRiskRequest request) {
        return post("/predict/diabetes", request);
    }

    public HeartRiskResponse predictParkinsons(ParkinsonsRiskRequest request) {
        return post("/predict/parkinsons", request);
    }

    public ModelMetricsResponse getHeartMetrics() {
        return get("/model/heart/metrics");
    }

    public ModelMetricsResponse getDiabetesMetrics() {
        return get("/model/diabetes/metrics");
    }

    public Map<String, Object> getParkinsonsMetrics() {
        try {
            return restClient.get()
                    .uri("/model/parkinsons/metrics")
                    .retrieve()
                    .body(new ParameterizedTypeReference<Map<String, Object>>() {
                    });
        } catch (ResourceAccessException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "The prediction service is not reachable right now");
        } catch (RestClientException e) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                    "The prediction service returned an unexpected response");
        }
    }

    private HeartRiskResponse post(String uri, Object body) {
        try {
            return restClient.post()
                    .uri(uri)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .onStatus(status -> status.value() == 422, (req, res) -> {
                        throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                                "The prediction service rejected these input values");
                    })
                    .body(HeartRiskResponse.class);
        } catch (ResourceAccessException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "The prediction service is not reachable right now");
        } catch (RestClientException e) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                    "The prediction service returned an unexpected response");
        }
    }

    private ModelMetricsResponse get(String uri) {
        try {
            return restClient.get()
                    .uri(uri)
                    .retrieve()
                    .body(ModelMetricsResponse.class);
        } catch (ResourceAccessException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "The prediction service is not reachable right now");
        } catch (RestClientException e) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                    "The prediction service returned an unexpected response");
        }
    }
}