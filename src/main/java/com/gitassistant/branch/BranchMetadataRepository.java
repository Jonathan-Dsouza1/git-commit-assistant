package com.gitassistant.branch;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class BranchMetadataRepository {

    private final Path metadataFile;
    private final ObjectMapper mapper = new ObjectMapper();

    public BranchMetadataRepository(Path repositoryRoot) {
        Path metadataDirectory = repositoryRoot.resolve(".gca");

        try {
            Files.createDirectories(metadataDirectory);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        this.metadataFile = metadataDirectory.resolve("branches.json");
    }

    public void save(BranchMetadata metadata) {

        Map<String, BranchMetadata> branches = loadAll();

        branches.put(metadata.branch(), metadata);

        try {
            mapper.writerWithDefaultPrettyPrinter()
                    .writeValue(metadataFile.toFile(), branches);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public BranchMetadata find(String branch) {
        return loadAll().get(branch);
    }

    private Map<String, BranchMetadata> loadAll() {

        if (!Files.exists(metadataFile)) {
            return new HashMap<>();
        }

        try {
            return mapper.readValue(
                    metadataFile.toFile(),
                    new TypeReference<>() {}
            );
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
