package buffer;

public class Main {
    public static void main(String[] args) throws InterruptedException {
        RingBuffer<String> first = new RingBuffer<>(10);
        RingBuffer<String> second = new RingBuffer<>(10);

        // 1) П'ять потоків-генераторів
        for (int i = 1; i <= 5; i++) {
            final int num = i;
            Thread producer = new Thread(() -> {
                int counter = 1;
                try {
                    while (true) {
                        first.put("Потік № " + num + " згенерував повідомлення " + counter++);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
            producer.setDaemon(true);
            producer.start();
        }

        // 2) Два потоки-перекладачі
        for (int i = 1; i <= 2; i++) {
            final int num = i;
            Thread translator = new Thread(() -> {
                try {
                    while (true) {
                        String msg = first.take();
                        second.put("Потік № " + num + " переклав повідомлення: " + msg);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
            translator.setDaemon(true);
            translator.start();
        }

        // 3) Основний потік читає 100 повідомлень
        for (int i = 1; i <= 100; i++) {
            System.out.println(i + ". " + second.take());
        }
        System.out.println("Основний потік прочитав 100 повідомлень. Програма завершується.");
    }
}