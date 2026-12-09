package com.gitassistant.cli;

import com.gitassistant.branch.BranchMetadata;
import com.gitassistant.branch.BranchMetadataRepository;
import com.gitassistant.git.GitClient;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

import java.nio.file.Path;
import java.time.Instant;
import java.util.concurrent.Callable;

@Command(name = "track", description = "Track the current feature branch")
public class TrackCommand implements Callable<Integer>{

    @Option(
            names = "--base",
            description = "Parent branch or Git reference"
    )
    private String base;

    @Option(
            names = "--base-commit",
            description = "Explicit original base commit SHA"
    )
    private String baseCommit;

    @Override
    public Integer call() {
        try {
            GitClient git = new GitClient(
                    Path.of("").toAbsolutePath()
            );

            Path root = git.getRepositoryRoot();

            git = new GitClient(root);

            String currentBranch = git.getCurrentBranch();

            if (currentBranch.isBlank()) {
                throw new IllegalStateException(
                        "Cannot track a detached HEAD."
                );
            }

            if (base == null && baseCommit == null) {
                throw new IllegalArgumentException(
                        "Specify --base or --base-commit."
                );
            }

            if (base != null && baseCommit != null) {
                throw new IllegalArgumentException(
                        "Specify only one base option."
                );
            }

            String resolvedBase = baseCommit != null
                    ? git.getCommitHash(baseCommit)
                    : git.getCommitHash(base);

            if (base != null && base.equals(currentBranch)) {
                throw new IllegalArgumentException(
                        "A branch cannot be its own base."
                );
            }

            String baseReference = base != null
                    ? base
                    : baseCommit;

            BranchMetadata metadata = new BranchMetadata(
                    currentBranch,
                    baseReference,
                    resolvedBase,
                    Instant.now().toString()
            );

            BranchMetadataRepository repository =
                    new BranchMetadataRepository(
                            git.getMetadataFilePath()
                    );

            repository.save(metadata);

            System.out.println(
                    "Successfully tracking: " + currentBranch
            );

            System.out.println(
                    "Base commit: " + resolvedBase
            );

            return 0;
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            return 1;
        }
    }
}
