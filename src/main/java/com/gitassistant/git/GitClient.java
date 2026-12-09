package com.gitassistant.git;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

public class GitClient {

    private final Path workingDirectory;

    public GitClient(Path workingDirectory) {
        this.workingDirectory = workingDirectory;
    }

    public String execute(String... arguments) {

        try {
            var command = new java.util.ArrayList<String>();

            command.add("git");
            command.addAll(List.of(arguments));

            ProcessBuilder builder = new ProcessBuilder(command);
            builder.directory(workingDirectory.toFile());
            builder.redirectErrorStream(true);

            Process process = builder.start();

            String output = new String(
                    process.getInputStream().readAllBytes()
            );

            int exitCode =  process.waitFor();

            if (exitCode != 0) {
                throw new RuntimeException(
                        "Git command failed: " + output
                );
            }

            return output.trim();

        } catch (IOException | InterruptedException e) {

            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }

            throw new RuntimeException(
                    "Unable to execute Git command", e
            );
        }
    }

    public Path getRepositoryRoot() {

        String root = execute(
                "rev-parse", "--show-toplevel"
        );

        return Path.of(root);
    }

    public String getCurrentBranch() {

        return execute(
                "branch", "--show-current"
        );
    }

    public String getCommitHash(String ref) {

        return execute(
                "rev-parse", "--verify", ref + "^{commit}"
        );
    }

    public Path getMetadataFilePath() {

        String gitPath = execute(
                "rev-parse",
                "--git-path",
                "gca/branches.json"
        );

        Path path = Path.of(gitPath);

        if (!path.isAbsolute()) {
            path = workingDirectory.resolve(path);
        }

        return path.normalize();
    }
}
