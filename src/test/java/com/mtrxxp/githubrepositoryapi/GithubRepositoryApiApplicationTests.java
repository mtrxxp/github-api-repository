package com.mtrxxp.githubrepositoryapi;

import com.github.tomakehurst.wiremock.junit5.WireMockTest;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.*;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.web.client.RestTemplate;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@WireMockTest(httpPort = 8089)
class GithubRepositoryApiApplicationTests {
    @LocalServerPort
    private int port;

    private final RestTemplate restTemplate = new RestTemplate();

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("github.api.url", () -> "http://localhost:8089");
    }

    @Test
    void shouldReturnNonForkRepositoriesWithBranches() {
        stubFor(get(urlEqualTo("/users/testuser/repos"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                                  [
                                      {
                                          "name": "repo1",
                                          "owner": {"login": "testuser"},
                                          "fork": false
                                      },
                                      {
                                          "name": "forked-repo",
                                          "owner": {"login": "testuser"},
                                          "fork": true
                                      },
                                      {
                                          "name": "repo2",
                                          "owner": {"login": "testuser"},
                                          "fork": false
                                      }
                                  ]
                                  """)));

        stubFor(get(urlEqualTo("/repos/testuser/repo1/branches"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                                  [
                                      {
                                          "name": "main",
                                          "commit": {"sha": "abc123"}
                                      },
                                      {
                                          "name": "develop",
                                          "commit": {"sha": "def456"}
                                      }
                                  ]
                                  """)));

        stubFor(get(urlEqualTo("/repos/testuser/repo2/branches"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                                  [
                                      {
                                          "name": "master",
                                          "commit": {"sha": "ghi789"}
                                      }
                                  ]
                                  """)));

        String url = "http://localhost:" + port + "/users/testuser/repositories";
        HttpHeaders headers = new HttpHeaders();
        headers.setAccept(java.util.List.of(MediaType.APPLICATION_JSON));
        HttpEntity<String> entity = new HttpEntity<>(headers);
        ResponseEntity<RepositoryDto[]> response = restTemplate.exchange(url, HttpMethod.GET, entity,
                RepositoryDto[].class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).hasSize(2);

        RepositoryDto repo1 = response.getBody()[0];
        assertThat(repo1.name()).isEqualTo("repo1");
        assertThat(repo1.ownerLogin()).isEqualTo("testuser");
        assertThat(repo1.branches()).hasSize(2);
        assertThat(repo1.branches().get(0).name()).isEqualTo("main");
        assertThat(repo1.branches().get(0).lastCommitSha()).isEqualTo("abc123");
        assertThat(repo1.branches().get(1).name()).isEqualTo("develop");
        assertThat(repo1.branches().get(1).lastCommitSha()).isEqualTo("def456");

        RepositoryDto repo2 = response.getBody()[1];
        assertThat(repo2.name()).isEqualTo("repo2");
        assertThat(repo2.ownerLogin()).isEqualTo("testuser");
        assertThat(repo2.branches()).hasSize(1);
        assertThat(repo2.branches().get(0).name()).isEqualTo("master");
        assertThat(repo2.branches().get(0).lastCommitSha()).isEqualTo("ghi789");
    }

    @Test
    void shouldReturn404WhenUserDoesNotExist() {
        stubFor(get(urlEqualTo("/users/nonexistentuser/repos"))
                .willReturn(aResponse()
                        .withStatus(404)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                                  {
                                      "message": "Not Found"
                                  }
                                  """)));

        String url = "http://localhost:" + port + "/users/nonexistentuser/repositories";
        HttpHeaders headers = new HttpHeaders();
        headers.setAccept(java.util.List.of(MediaType.APPLICATION_JSON));
        HttpEntity<String> entity = new HttpEntity<>(headers);

        try {
            restTemplate.exchange(url, HttpMethod.GET, entity, ErrorResponse.class);
        } catch (org.springframework.web.client.HttpClientErrorException.NotFound ex) {
            assertThat(ex.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
            String responseBody = ex.getResponseBodyAsString();
            assertThat(responseBody).contains("\"status\":404");
            assertThat(responseBody).contains("\"message\":\"User 'nonexistentuser' not found\"");
        }
    }

    @Test
    void shouldReturnEmptyListWhenUserHasOnlyForkedRepositories() {
        stubFor(get(urlEqualTo("/users/forker/repos"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                                  [
                                      {
                                          "name": "forked-repo1",
                                          "owner": {"login": "forker"},
                                          "fork": true
                                      },
                                      {
                                          "name": "forked-repo2",
                                          "owner": {"login": "forker"},
                                          "fork": true
                                      }
                                  ]
                                  """)));

        String url = "http://localhost:" + port + "/users/forker/repositories";
        HttpHeaders headers = new HttpHeaders();
        headers.setAccept(java.util.List.of(MediaType.APPLICATION_JSON));
        HttpEntity<String> entity = new HttpEntity<>(headers);
        ResponseEntity<RepositoryDto[]> response = restTemplate.exchange(url, HttpMethod.GET, entity,
                RepositoryDto[].class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEmpty();
    }

    @Test
    void shouldReturnEmptyListWhenUserHasNoRepositories() {
        stubFor(get(urlEqualTo("/users/emptyuser/repos"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("[]")));

        String url = "http://localhost:" + port + "/users/emptyuser/repositories";
        HttpHeaders headers = new HttpHeaders();
        headers.setAccept(java.util.List.of(MediaType.APPLICATION_JSON));
        HttpEntity<String> entity = new HttpEntity<>(headers);
        ResponseEntity<RepositoryDto[]> response = restTemplate.exchange(url, HttpMethod.GET, entity,
                RepositoryDto[].class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEmpty();
    }
}
