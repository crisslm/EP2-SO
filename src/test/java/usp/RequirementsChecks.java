package usp;

import java.nio.file.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import usp.ReadWriteImplementation.Action.*;
import usp.SingleLockImplementation.Action2.ThreadsManager2;

public class RequirementsChecks {
    static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
    static void rejects(Runnable action) {
        try { action.run(); } catch (IllegalArgumentException | IllegalStateException expected) { return; }
        throw new AssertionError("Entrada inválida aceita");
    }
    static void bounded(Runnable action) throws Exception {
        AtomicReference<Throwable> failure = new AtomicReference<>();
        Thread t = new Thread(() -> { try { action.run(); } catch (Throwable e) { failure.set(e); } });
        t.setDaemon(true); t.start(); t.join(2000);
        check(!t.isAlive(), "Validação entrou em laço infinito");
        if (failure.get() != null) throw new AssertionError(failure.get());
    }
    public static void main(String[] args) throws Exception {
        int failures = 0;
        Path temp = Files.createTempDirectory("ep02-input-");
        try {
            for (String name : new String[]{"missing", "short"}) {
                if (name.equals("short")) Files.writeString(temp.resolve(name), "word\n");
                ArrayList<String> target = new ArrayList<>();
                try {
                    rejects(() -> new PopulateArray(temp.resolve(name).toString(), target).populate());
                    check(target.isEmpty(), "Carga parcial publicada");
                    System.out.println("PASS loader " + name);
                } catch (AssertionError e) { failures++; System.out.println("FAIL loader " + name + ": " + e); }
            }
            ArrayList<String> real = new ArrayList<>();
            new PopulateArray("src/main/java/usp/bd.txt", real).populate();
            check(real.size() == 36242, "Base real inválida");
            for (boolean single : new boolean[]{false, true}) {
                for (int[] counts : new int[][]{{-1,101},{0,99},{101,0},{Integer.MAX_VALUE,101}}) {
                    try {
                        bounded(() -> rejects(() -> create(single, real, new Thread[100], counts[0], counts[1])));
                        System.out.println("PASS invalid counts single=" + single + " " + Arrays.toString(counts));
                    } catch (AssertionError e) { failures++; System.out.println("FAIL counts " + e); }
                }
                for (Thread[] threads : new Thread[][]{new Thread[99], occupied()}) {
                    try {
                        bounded(() -> rejects(() -> create(single, real, threads, 50, 50)));
                        System.out.println("PASS invalid array single=" + single);
                    } catch (AssertionError e) { failures++; System.out.println("FAIL array " + e); }
                }
            }
        } finally {
            Files.deleteIfExists(temp.resolve("short")); Files.delete(temp);
        }
        populations();
        concurrency();
        workerContracts();
        check(failures == 0, failures + " falhas de requisitos");
    }
    static void populations() {
        Set<Thread> all = Collections.newSetFromMap(new IdentityHashMap<>());
        for (boolean single : new boolean[]{false, true}) {
            for (int readers = 0; readers <= 100; readers++) {
                Thread[] workers = new Thread[100];
                create(single, new ArrayList<>(List.of("word")), workers, 100-readers, readers);
                int actualReaders = 0;
                for (Thread worker : workers) {
                    check(worker.getState() == Thread.State.NEW && all.add(worker), "Worker iniciado/reutilizado");
                    if (worker instanceof usp.ReadWriteImplementation.Entities.Reader ||
                        worker instanceof usp.SingleLockImplementation.Entities2.Reader2) actualReaders++;
                }
                check(actualReaders == readers, "Proporção incorreta");
            }
        }
        System.out.println("PASS 101 proportions: 100 fresh NEW workers per model and ratio");
    }
    static void concurrency() throws Exception {
        ReadWriteController c = new ReadWriteController();
        AtomicReference<Throwable> error = new AtomicReference<>();
        c.startRead();
        Thread writer = new Thread(() -> {
            try { c.startWrite(); c.endWrite(); } catch (Throwable e) { error.set(e); }
        });
        writer.setDaemon(true);
        writer.start();
        try {
            BenchmarkRegressionChecks.awaitState(writer, Thread.State.WAITING);
            // Um leitor ativo e escritor esperando não impedem um segundo leitor.
            bounded(() -> { try { c.startRead(); c.endRead(); }
                catch (InterruptedException e) { throw new AssertionError(e); } });
            check(writer.isAlive(), "Escritor entrou com leitor ativo");
        } finally { c.endRead(); }
        BenchmarkRegressionChecks.join(writer);
        check(error.get() == null, "Escritor falhou");
        c.startWrite();
        Thread reader = new Thread(() -> {
            try { c.startRead(); c.endRead(); } catch (Throwable e) { error.set(e); }
        });
        reader.setDaemon(true); reader.start();
        try { BenchmarkRegressionChecks.awaitState(reader, Thread.State.WAITING); }
        finally { c.endWrite(); }
        BenchmarkRegressionChecks.join(reader);
        check(error.get() == null, "Leitor falhou");
        System.out.println("PASS concurrent readers, reader preference and exclusive writer");
    }
    static void workerContracts() throws Exception {
        for (int type = 0; type < 4; type++) {
            var base = new BenchmarkRegressionChecks.Counting();
            ReadWriteController c = new ReadWriteController(); Object lock = new Object();
            Thread worker = switch (type) {
                case 0 -> new usp.ReadWriteImplementation.Entities.Reader(base, c);
                case 1 -> new usp.ReadWriteImplementation.Entities.Writer(base, c);
                case 2 -> new usp.SingleLockImplementation.Entities2.Reader2(base, lock);
                default -> new usp.SingleLockImplementation.Entities2.Writer2(base, lock);
            };
            AtomicReference<Throwable> error = new AtomicReference<>();
            worker.setUncaughtExceptionHandler((t,e) -> error.set(e));
            worker.start(); BenchmarkRegressionChecks.join(worker);
            check(error.get() == null, "Worker falhou");
            check(base.accesses.get() == 100, "Worker não fez 100 acessos");
            for (String value : base) check(value.equals("word") ||
                (type % 2 == 1 && value.equals("MODIFICADO")), "Valor incorreto");
            if (type % 2 == 1) check(base.contains("MODIFICADO"), "Escritor não modificou");
        }
        System.out.println("PASS individual access counts and writer literal");
    }
    static Thread[] occupied() { Thread[] ts = new Thread[100]; ts[0] = new Thread(); return ts; }
    static void create(boolean single, ArrayList<String> lines, Thread[] ts, int w, int r) {
        if (single) new ThreadsManager2(lines, new Object(), ts, w, r).create();
        else new ThreadsManager(lines, new ReadWriteController(), ts, w, r).create();
    }
}
