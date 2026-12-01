import java.util.List;
import java.util.Scanner;
import java.util.function.Function;
import java.util.function.IntFunction;
import java.util.function.IntPredicate;
import java.util.function.IntToLongFunction;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class Main {

    // Сума всіх дільників числа n, крім самого n (перебір до √n)
    static final IntToLongFunction sumOfDivisors = n ->
            n <= 1 ? 0 :
                    1 + IntStream.rangeClosed(2, (int) Math.sqrt(n))
                            .filter(d -> n % d == 0)
                            .mapToLong(d -> (d == n / d) ? d : d + n / d)
                            .sum();

    // Перевірка, чи є число досконалим
    static final IntPredicate isPerfect = n -> n > 1 && sumOfDivisors.applyAsLong(n) == n;

    // Пошук усіх досконалих чисел від 1 до limit
    static final IntFunction<List<Integer>> findPerfectNumbers = limit ->
            IntStream.rangeClosed(1, limit)
                    .filter(isPerfect)
                    .boxed()
                    .collect(Collectors.toList());

    // Розклад числа у вигляді суми дільників, наприклад: 6 = 1 + 2 + 3
    static final Function<Integer, String> toDivisorsString = n ->
            n + " = " + IntStream.rangeClosed(1, n / 2)
                    .filter(d -> n % d == 0)
                    .mapToObj(String::valueOf)
                    .collect(Collectors.joining(" + "));

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.print("Введіть додатне число n: ");

        if (!scanner.hasNextInt()) {
            System.out.println("Помилка: потрібно ввести ціле число.");
            return;
        }

        int n = scanner.nextInt();
        if (n < 1) {
            System.out.println("Помилка: число має бути додатним.");
            return;
        }

        List<Integer> perfectNumbers = findPerfectNumbers.apply(n);

        if (perfectNumbers.isEmpty()) {
            System.out.println("У діапазоні [1; " + n + "] досконалих чисел немає.");
        } else {
            System.out.println("Досконалі числа в діапазоні [1; " + n + "]: " + perfectNumbers);
            perfectNumbers.stream()
                    .map(toDivisorsString)
                    .forEach(System.out::println);
        }
    }
}