import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class CarParkLock {
    private final int capacity;
    private int spaces;
    
    // Αμοιβαίος αποκλεισμός και μεταβλητή συνθήκης
    private final Lock lock = new ReentrantLock();
    private final Condition spaceAvailable = lock.newCondition();

    public CarParkLock(int capacity) {
        this.capacity = capacity;
        this.spaces = capacity; 
    }

    public void enter() {
        lock.lock(); 
        try {
            // SOS: Πάντα while, ποτέ if, για αποφυγή spurious wakeups
            while (spaces == 0) {
                spaceAvailable.await(); 
            }
            spaces--;
            System.out.println("Όχημα εισήλθε. Ελεύθερες θέσεις: " + spaces);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            // SOS: Το ξεκλείδωμα μπαίνει πάντα στο finally block
            lock.unlock(); 
        }
    }

    public void leave() {
        lock.lock();
        try {
            spaces++;
            System.out.println("Όχημα εξήλθε. Ελεύθερες θέσεις: " + spaces);
            // Ειδοποίηση ενός νήματος που περιμένει στην πύλη
            spaceAvailable.signal(); 
        } finally {
            lock.unlock();
        }
    }
}