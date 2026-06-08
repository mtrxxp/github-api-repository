package com.mtrxxp.githubrepositoryapi;

import java.util.List;

record RepositoryDto(
        String name,
        String ownerLogin,
        List<BranchDto> branches
) {
}
