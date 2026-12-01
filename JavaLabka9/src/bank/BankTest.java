package bank;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;

public class BankTest {
    private static final int ACCOUNTS = 100;
    private static final int THREADS = 5000;

    public static void main(String[] args) throws InterruptedException {
        Random random = new Random();
        List<Account> accounts = new ArrayList<>();

        // 1. Створюємо рахунки з випадковою сумою
        for (int i = 0; i < ACCOUNTS; i++) {
            accounts.add(new Account(i, random.nextInt(10_000)));
        }

        // 2. Рахуємо загальну суму до переказів
        long before = totalMoney(accounts);
        System.out.println("Рахунків: " + ACCOUNTS);
        System.out.println("Сума грошей ДО переказів:    " + before);

        Bank bank = new Bank();
        AtomicInteger success = new AtomicInteger();
        AtomicInteger failed = new AtomicInteger();

        // 3. Запускаємо тисячі потоків з випадковими переказами
        List<Thread> threads = new ArrayList<>();
        for (int i = 0; i < THREADS; i++) {
            Thread t = new Thread(() -> {
                ThreadLocalRandom r = ThreadLocalRandom.current();
                Account from = accounts.get(r.nextInt(ACCOUNTS));
                Account to = accounts.get(r.nextInt(ACCOUNTS));
                int amount = r.nextInt(1, 5_000);
                if (bank.transfer(from, to, amount)) {
                    success.incrementAndGet();
                } else {
                    failed.incrementAndGet();
                }
            });
            threads.add(t);
            t.start();
        }

        // 4. Чекаємо завершення всіх потоків
        for (Thread t : threads) {
            t.join();
        }

        long after = totalMoney(accounts);
        System.out.println("Потоків: " + THREADS);
        System.out.println("Успішних переказів: " + success.get());
        System.out.println("Відхилених (не вистачило коштів / той самий рахунок): " + failed.get());
        System.out.println("Сума грошей ПІСЛЯ переказів: " + after);
        System.out.println(before == after ? "Суми збігаються — тест пройдено"
                : "ПОМИЛКА: суми не збігаються!");

        boolean negative = accounts.stream().anyMatch(a -> a.getBalance() < 0);
        System.out.println("Від'ємних балансів: " + (negative ? "є (помилка)" : "немає"));
    }

    private static long totalMoney(List<Account> accounts) {
        long sum = 0;
        for (Account a : accounts) {
            sum += a.getBalance();
        }
        return sum;
    }
}