package com.medivanta.backend.prediction;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;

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
        try {
            return restClient.post()
                    .uri("/predict/heart")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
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
    
    public ModelMetricsResponse getHeartMetrics() {
        try {
            return restClient.get()
                    .uri("/model/heart/metrics")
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