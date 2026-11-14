package usp;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Locale;
import usp.ReadWriteImplementation.Action.PopulateArray;
import usp.ReadWriteImplementation.Implementation.Readers_and_Writers_Implementation;
import usp.SingleLockImplementation.Implementation.Single_Lock_implementation;

/** Coleta sem GUI. Escritas de resultados ocorrem fora de todas as medições. */
public final class BenchmarkMain {
    public static void main(String[] args) throws IOException {
        boolean smoke = args.length == 2 && args[0].equals("--smoke");
        if (!(args.length == 1 && !args[0].startsWith("--")) && !smoke) {
            throw new IllegalArgumentException("Uso: BenchmarkMain [--smoke] DIRETORIO_NOVO");
        }
        Path output = Path.of(args[smoke ? 1 : 0]);
        ArrayList<String> original = new ArrayList<>();
        new PopulateArray("src/main/java/usp/bd.txt", original).populate();
        Files.createDirectory(output); // Nunca sobrescreve uma coleta anterior.
        Files.writeString(output.resolve("ambiente.txt"),
            "modo=" + (smoke ? "smoke (não usar no relatório)" : "completo") + "\n"
            + "inicio=" + java.time.Instant.now() + "\n"
            + "java=" + System.getProperty("java.runtime.version") + "\n"
            + "vm=" + System.getProperty("java.vm.name") + "\n"
            + "os=" + System.getProperty("os.name") + " " + System.getProperty("os.version") + "\n"
            + "arch=" + System.getProperty("os.arch") + "\n"
            + "processadores=" + Runtime.getRuntime().availableProcessors() + "\n"
            + "base_sha256=" + sha256(Path.of("src/main/java/usp/bd.txt")) + "\n",
            StandardCharsets.UTF_8);
        int repetitions = smoke ? 1 : 50;
        int step = smoke ? 50 : 1;
        long[][] totals = new long[2][101];
        StringBuilder raw = new StringBuilder("implementacao,leitores,escritores,repeticao,tempo_ms\n");
        var rw = new Readers_and_Writers_Implementation();
        var sl = new Single_Lock_implementation();
        try {
            for (int model = 0; model < 2; model++) {
                // Mesmo estado inicial para cada versão. A base permanece em RAM entre rodadas.
                ArrayList<String> base = new ArrayList<>(original);
                for (int readers = 0; readers <= 100; readers += step) {
                    for (int run = 1; run <= repetitions; run++) {
                        int elapsed = model == 0 ? rw.RWImplementation(100-readers, readers, base)
                                                : sl.SLImplementation(100-readers, readers, base);
                        totals[model][readers] += elapsed;
                        raw.append(model == 0 ? "RW" : "SL").append(',').append(readers)
                            .append(',').append(100-readers).append(',').append(run)
                            .append(',').append(elapsed).append('\n');
                    }
                }
            }
        } catch (RuntimeException | Error failure) {
            // O manager já aguardou os workers; não há medição em andamento aqui.
            boolean interrupted = Thread.interrupted();
            try {
                Files.writeString(output.resolve("rodadas.csv"), raw, StandardCharsets.UTF_8);
                Files.writeString(output.resolve("FALHOU"), "Coleta incompleta: " + failure + "\n");
            } catch (IOException savingFailure) {
                failure.addSuppressed(savingFailure);
            } finally {
                if (interrupted) Thread.currentThread().interrupt();
            }
            throw failure;
        }
        StringBuilder means = new StringBuilder("leitores,escritores,repeticoes,rw_ms,sl_ms,ganho_percentual\n");
        for (int readers = 0; readers <= 100; readers += step) {
            double rwMean = totals[0][readers] / (double) repetitions;
            double slMean = totals[1][readers] / (double) repetitions;
            String gain = slMean == 0 ? "" : String.format(Locale.ROOT, "%.6f", 100*(slMean-rwMean)/slMean);
            means.append(String.format(Locale.ROOT, "%d,%d,%d,%.6f,%.6f,%s%n",
                readers, 100-readers, repetitions, rwMean, slMean, gain));
        }
        Files.writeString(output.resolve("rodadas.csv"), raw, StandardCharsets.UTF_8);
        Files.writeString(output.resolve("medias.csv"), means, StandardCharsets.UTF_8);
        Files.writeString(output.resolve("CONCLUIDO"), "fim=" + java.time.Instant.now() + "\n");
        System.out.println("Coleta " + (smoke ? "de teste" : "completa") + " concluída em " + output);
    }

    private static String sha256(Path path) throws IOException {
        try {
            return java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256")
                .digest(Files.readAllBytes(path)));
        } catch (java.security.NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
