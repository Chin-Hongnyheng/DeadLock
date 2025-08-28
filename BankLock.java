import java.util.concurrent.locks.ReentrantLock;

public class BankLock {
    private int balance = 0;
    private final ReentrantLock lock = new ReentrantLock();
    private final String name;

    public BankLock(String name) {
        this.name = name;
    }

    public String toString() {
        return name;
    }

    public void deposit(int amount) {
        lock.lock();
        try {
            Thread.sleep(100); // Simulate delay
            balance += amount;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            lock.unlock();
        }
    }

    public void withdraw(int amount) {
        lock.lock();
        try {
            Thread.sleep(100); // Simulate delay
            balance -= amount;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            lock.unlock();
        }
    }

    public int getValue() {
        lock.lock();
        try {
            return balance;
        } finally {
            lock.unlock();
        }
    }

    public void transfer(BankLock target, int amount) {
        this.lock.lock();
        try {
            target.lock.lock();
            try {
                this.withdraw(amount);
                target.deposit(amount);
                System.out.println(Thread.currentThread().getName() + " transferred " + amount + " from " + this
                        + " to " + target);
            } finally {
                target.lock.unlock();
            }
        } finally {
            this.lock.unlock();
        }
    }

    public static void main(String[] args) {
        BankLock account1 = new BankLock("Account1");
        BankLock account2 = new BankLock("Account2");

        account1.deposit(1000);
        account2.deposit(1000);

        Thread t1 = new Thread(() -> account1.transfer(account2, 100), "Thread1");
        Thread t2 = new Thread(() -> account2.transfer(account1, 100), "Thread2");

        t1.start();
        t2.start();

        try {
            t1.join();
            t2.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        System.out.println("Final balance of account1: " + account1.getValue());
        System.out.println("Final balance of account2: " + account2.getValue());
    }
}
