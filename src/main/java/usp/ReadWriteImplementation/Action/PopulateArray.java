package usp.ReadWriteImplementation.Action;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class PopulateArray {
    private final String path;
    private final List<String> lines;

    public PopulateArray(String path, List<String> lines) {
        this.path = path;
        this.lines = lines;
    }

    public void populate() {
        final List<String> loaded;
        try {
            loaded = Files.readAllLines(Path.of(path), StandardCharsets.UTF_8);
        } catch (IOException ex) {
            throw new IllegalStateException("Não foi possível carregar a base: " + path, ex);
        }
        if (loaded.size() != 36_242 || loaded.stream().anyMatch(String::isBlank)) {
            throw new IllegalArgumentException("A base deve conter 36.242 linhas não vazias");
        }
        // Publica somente depois da leitura e validação completas, fora da medição.
        lines.clear();
        lines.addAll(loaded);
    }
}
