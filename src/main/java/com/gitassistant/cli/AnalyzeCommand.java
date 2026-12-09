package com.gitassistant.cli;

import com.gitassistant.branch.BranchMetadataRepository;
import com.gitassistant.diff.DiffService;
import com.gitassistant.git.GitClient;
import picocli.CommandLine.Option;
import picocli.CommandLine.Command;

import java.nio.file.Path;
import java.util.concurrent.Callable;

@Command(name = "analyze", description = "Analyze feature branch changes")
public class AnalyzeCommand implements Callable<Integer> {

    @Option(
            names = "--patch",
            description = "Display the actual code diff"
    )
    private boolean patch;

    @Override
    public Integer call() {
        try {
            GitClient git = new GitClient(
                    Path.of("").toAbsolutePath()
            );

            Path root = git.getRepositoryRoot();

            git = new GitClient(root);

            BranchMetadataRepository repository =
                    new BranchMetadataRepository(
                            git.getMetadataFilePath()
                    );

            DiffService diffService =
                    new DiffService(git, repository);

            diffService.analyze();

            if (patch) {
                System.out.println("\n===== CODE DIFF =====");
                diffService.showPatch();
            }

            return 0;
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            return 1;
        }
    }
}
