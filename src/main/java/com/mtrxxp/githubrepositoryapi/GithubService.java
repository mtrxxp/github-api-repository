package com.mtrxxp.githubrepositoryapi;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GithubService {
    private final GithubClient githubClient;

    GithubService(GithubClient githubClient) {
        this.githubClient = githubClient;
    }

    List<RepositoryDto> getUserRepositories(String username) {
        List<Repository> repositories = githubClient.getUserRepositories(username);

        return repositories.stream()
                .filter(repo -> !repo.fork())
                .map(repo -> {
                    List<Branch> branches = githubClient.getRepositoryBranches(username, repo.name());
                    List<BranchDto> branchDtos = branches.stream()
                            .map(branch -> new BranchDto(branch.name(), branch.commit().sha()))
                            .toList();
                    return new RepositoryDto(repo.name(), repo.owner().login(), branchDtos);
                })
                .toList();
    }
}
