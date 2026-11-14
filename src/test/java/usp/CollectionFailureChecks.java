package usp;

import java.nio.file.*;

public class CollectionFailureChecks {
    public static void main(String[] args) throws Exception {
        Path output = Path.of(args[0]);
        Thread.currentThread().interrupt();
        try {
            BenchmarkMain.main(new String[]{"--smoke", output.toString()});
            throw new AssertionError("Coleta interrompida aceita");
        } catch (IllegalStateException expected) {
            if (!Thread.currentThread().isInterrupted()) throw new AssertionError("Flag perdida");
        } finally { Thread.interrupted(); }
        if (!Files.exists(output.resolve("FALHOU")) || !Files.exists(output.resolve("rodadas.csv"))
                || Files.exists(output.resolve("CONCLUIDO")) || Files.exists(output.resolve("medias.csv"))) {
            throw new AssertionError("Coleta inválida sem identificação/CSV parcial");
        }
        System.out.println("PASS coleta interrompida preserva flag e identifica resultado parcial");
    }
}
