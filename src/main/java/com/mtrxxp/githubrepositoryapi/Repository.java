package com.mtrxxp.githubrepositoryapi;

record Repository(
        String name,
        Owner owner,
        boolean fork
) {
}
record Owner(
        String login
) {}
