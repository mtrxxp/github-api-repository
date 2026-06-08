package com.mtrxxp.githubrepositoryapi;

record Branch(
        String name,
        Commit commit
) {
}
record Commit(
        String sha
) {}