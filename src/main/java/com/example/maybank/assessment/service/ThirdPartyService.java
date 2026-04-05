package com.example.maybank.assessment.service;

import com.example.maybank.assessment.dto.ThirdPartyPostDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ThirdPartyService {

    private final RestTemplate restTemplate;

    @Value("${app.third-party.base-url}")
    private String baseUrl;

    public List<ThirdPartyPostDto> getPostsByUserId(Integer userId) {
        String url = baseUrl + "/posts?userId=" + userId;
        log.info("Calling third-party API: {}", url);

        try {
            ResponseEntity<List<ThirdPartyPostDto>> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<>() {}
            );

            List<ThirdPartyPostDto> posts = response.getBody();
            log.info("Received {} posts from third-party API", posts != null ? posts.size() : 0);
            return posts != null ? posts : Collections.emptyList();

        } catch (RestClientException e) {
            log.error("Error calling third-party API: {}", e.getMessage(), e);
            return Collections.emptyList();
        }
    }

    public ThirdPartyPostDto getPostById(Integer postId) {
        String url = baseUrl + "/posts/" + postId;
        log.info("Calling third-party API: {}", url);

        try {
            return restTemplate.getForObject(url, ThirdPartyPostDto.class);
        } catch (RestClientException e) {
            log.error("Error calling third-party API for post {}: {}", postId, e.getMessage(), e);
            return null;
        }
    }
}
