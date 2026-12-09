package com.gitassistant;

import com.gitassistant.cli.AnalyzeCommand;
import com.gitassistant.cli.TrackCommand;
import picocli.CommandLine;
import picocli.CommandLine.Command;

@Command(
        name = "gca",
        mixinStandardHelpOptions = true,
        version = "1.0",
        description = "Git Commit Assistant",
        subcommands = {
                TrackCommand.class,
                AnalyzeCommand.class
        }
)
public class GitAssistantApplication {
    public static void main(String[] args) {
        int exitCode = new CommandLine(
                new GitAssistantApplication()
        ).execute(args);

        System.exit(exitCode);
    }
}