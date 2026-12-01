package buffer;

public class RingBuffer<T> {

    // Вузол зв'язного списку
    private static class Node<T> {
        T value;
        Node<T> next;
    }

    private Node<T> head; // звідси читаємо
    private Node<T> tail; // сюди пишемо

    public RingBuffer(int capacity) {
        // Створюємо capacity + 1 вузлів і замикаємо їх у кільце.
        // Один вузол завжди порожній, щоб відрізнити "повний" від "порожній".
        Node<T> first = new Node<>();
        Node<T> current = first;
        for (int i = 0; i < capacity; i++) {
            current.next = new Node<>();
            current = current.next;
        }
        current.next = first; // замкнули кільце
        head = first;
        tail = first;
    }

    private boolean isEmpty() { return head == tail; }
    private boolean isFull()  { return tail.next == head; }

    public synchronized void put(T item) throws InterruptedException {
        while (isFull()) {
            wait(); // буфер повний — чекаємо, поки звільниться місце
        }
        tail.value = item;
        tail = tail.next; // зсуваємо кінцевий індекс
        notifyAll();      // будимо тих, хто чекає на дані
    }

    public synchronized T take() throws InterruptedException {
        while (isEmpty()) {
            wait(); // буфер порожній — чекаємо, поки з'являться дані
        }
        T item = head.value;
        head.value = null;
        head = head.next; // зсуваємо головний індекс
        notifyAll();      // будимо тих, хто чекає на вільне місце
        return item;
    }
}