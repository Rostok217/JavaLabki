package bank;

import java.util.concurrent.locks.Lock;

public class Bank {

    public boolean transfer(Account from, Account to, int amount) {
        if (from == to || amount <= 0) {
            return false;
        }

        // Блокуємо рахунки завжди в одному порядку: спочатку з меншим id
        Account first  = from.getId() < to.getId() ? from : to;
        Account second = from.getId() < to.getId() ? to : from;

        Lock lock1 = first.getLock();
        Lock lock2 = second.getLock();

        lock1.lock();
        try {
            lock2.lock();
            try {
                if (from.getBalance() < amount) {
                    return false; // недостатньо коштів — переказ не виконуємо
                }
                from.withdraw(amount);
                to.deposit(amount);
                return true;
            } finally {
                lock2.unlock();
            }
        } finally {
            lock1.unlock();
        }
    }
}