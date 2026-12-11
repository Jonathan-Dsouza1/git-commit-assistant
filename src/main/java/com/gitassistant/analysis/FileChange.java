package com.gitassistant.analysis;

public record FileChange(
        String filePath,
        String oldFilePath,
        ChangeType changeType,
        ChangeScope scope,
        String oldContent,
        String newContent,
        boolean binary
) {}
