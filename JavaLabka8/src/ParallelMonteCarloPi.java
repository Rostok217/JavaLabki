import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.SplittableRandom;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class ParallelMonteCarloPi {

    // Загальна кількість "кинутих" точок
    private static final long ITERATIONS = 1_000_000_000L;
    // Базове зерно генератора
    private static final long SEED = 42L;

    public static void main(String[] args) throws Exception {
        if (args.length != 1) {
            System.out.println("Usage: java ParallelMonteCarloPi <threads>");
            return;
        }

        int threads = Integer.parseInt(args[0]);
        if (threads < 1) {
            System.out.println("Number of threads must be >= 1");
            return;
        }

        long start = System.nanoTime();

        ExecutorService executor = Executors.newFixedThreadPool(threads);
        List<Future<Long>> results = new ArrayList<>();

        // Ділимо всі ітерації порівну між потоками
        long perThread = ITERATIONS / threads;
        long remainder = ITERATIONS % threads;

        for (int i = 0; i < threads; i++) {
            // Залишок від ділення віддаємо першим потокам
            long count = perThread + (i < remainder ? 1 : 0);
            long threadSeed = SEED + i;
            results.add(executor.submit(() -> countInsideCircle(count, threadSeed)));
        }

        // Збираємо результати з усіх потоків
        long inside = 0;
        for (Future<Long> f : results) {
            inside += f.get();
        }
        executor.shutdown();

        double pi = 4.0 * inside / ITERATIONS;
        double timeMs = (System.nanoTime() - start) / 1_000_000.0;

        System.out.printf(Locale.US, "PI is %.5f%n", pi);
        System.out.printf(Locale.US, "THREADS %d%n", threads);
        System.out.printf(Locale.US, "ITERATIONS %,d%n", ITERATIONS);
        System.out.printf(Locale.US, "TIME %.2fms%n", timeMs);
    }

    // Рахує, скільки з n випадкових точок потрапило в чверть одиничного кола
    private static long countInsideCircle(long n, long seed) {
        SplittableRandom random = new SplittableRandom(seed);
        long inside = 0;
        for (long i = 0; i < n; i++) {
            double x = random.nextDouble();
            double y = random.nextDouble();
            if (x * x + y * y <= 1.0) {
                inside++;
            }
        }
        return inside;
    }
}