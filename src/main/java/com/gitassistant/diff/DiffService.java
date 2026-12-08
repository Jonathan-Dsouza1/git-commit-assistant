package com.gitassistant.diff;

import com.gitassistant.branch.BranchMetadata;
import com.gitassistant.branch.BranchMetadataRepository;
import com.gitassistant.git.GitClient;

public class DiffService {

    private final GitClient gitClient;
    private final BranchMetadataRepository metadataRepository;

    public DiffService(
            GitClient gitClient,
            BranchMetadataRepository metadataRepository
    ) {
        this.gitClient = gitClient;
        this.metadataRepository = metadataRepository;
    }

    public void analyze() {
        String currentBranch = gitClient.getCurrentBranch();

        if (currentBranch.isBlank()) {
            throw new IllegalStateException(
                    "Cannot analyze a detached HEAD."
            );
        }

        BranchMetadata metadata = metadataRepository.find(currentBranch);

        if (metadata == null) {
            throw new IllegalStateException(
                    "Branch is not registered. Run gca track first."
            );
        }

        String baseCommit = metadata.baseCommit();

        System.out.println("\nBranch: " + currentBranch);
        System.out.println("Base: " + metadata.baseRef());
        System.out.println("Base commit: " + baseCommit);

        System.out.println("\n===== CHANGED FILES =====");

        String changedFiles = gitClient.execute(
                "diff",
                "--name-status",
                "--no-ext-diff",
                baseCommit,
                "--"
        );

        System.out.println(
                changedFiles.isBlank()
                        ? "No tracked file changes."
                        : changedFiles
        );

        System.out.println("\n===== CHANGE SUMMARY =====");

        String summary = gitClient.execute(
                "diff",
                "--stat",
                baseCommit,
                "--"
        );

        System.out.println(
                summary.isBlank() ? "No changes." : summary
        );

        System.out.println("\n===== WORKING TREE STATUS =====");

        String status = gitClient.execute(
                "status",
                "--short"
        );

        System.out.println(
                status.isBlank() ? "Working tree clean." : status
        );
    }

    public void showPatch() {

        String currentBranch = gitClient.getCurrentBranch();

        BranchMetadata metadata =
                metadataRepository.find(currentBranch);

        if (metadata == null) {
            throw new IllegalStateException(
                    "Branch is not registered."
            );
        }

        String patch = gitClient.execute(
                "diff",
                "--no-ext-diff",
                "--no-color",
                metadata.baseCommit(),
                "--"
        );

        System.out.println(patch);
    }
}
