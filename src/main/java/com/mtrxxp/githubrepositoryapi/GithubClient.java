package com.mtrxxp.githubrepositoryapi;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Component
public class GithubClient {
    private final RestTemplate restTemplate;
    private final String githubApiUrl;

    GithubClient(RestTemplate restTemplate, @Value("${github.api.url:https://api.github.com}") String githubApiUrl) {
        this.restTemplate = restTemplate;
        this.githubApiUrl = githubApiUrl;
    }

    List<Repository> getUserRepositories(String username) {
        try {
            String url = githubApiUrl + "/users/" + username + "/repos";
            ResponseEntity<List<Repository>> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<>() {}
            );
            return response.getBody();
        } catch (HttpClientErrorException.NotFound e) {
            throw new UserNotFoundException("User '" + username + "' not found");
        }
    }

    List<Branch> getRepositoryBranches(String username, String repositoryName) {
        String url = githubApiUrl + "/repos/" + username + "/" + repositoryName + "/branches";
        ResponseEntity<List<Branch>> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<>() {}
        );
        return response.getBody();
    }
}
