package com.gitassistant.branch;

public record BranchMetadata(
        String branch,
        String baseRef,
        String baseCommit,
        String trackedAt
) {}
