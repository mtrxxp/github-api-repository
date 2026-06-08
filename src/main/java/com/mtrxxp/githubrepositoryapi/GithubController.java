package com.mtrxxp.githubrepositoryapi;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class GithubController {
    private final GithubService githubService;

    GithubController(GithubService githubService) {
        this.githubService = githubService;
    }

    @GetMapping(value = "/users/{username}/repositories", produces = MediaType.APPLICATION_JSON_VALUE)
    List<RepositoryDto> getUserRepositories(@PathVariable String username) {
        return githubService.getUserRepositories(username);
    }
}
