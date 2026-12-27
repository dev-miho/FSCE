import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.util.concurrent.locks.*;

public class Main {
    static class Ticket {
        final int id, category;
        Ticket(int id, int category) { this.id = id; this.category = category; }
    }

    static class Customer {
        final int id, category;
        Customer(int id, int category) { this.id = id; this.category = category; }
    }

    // Споделена состојба
    static final List<Ticket> allTickets = new ArrayList<>();
    static final ReentrantReadWriteLock rwLock = new ReentrantReadWriteLock();
    static final BlockingQueue<Customer> customerQueue = new LinkedBlockingQueue<>();
    static final ReentrantLock salesLock = new ReentrantLock();


    // Евиденција за продадени билети
    static final Set<Integer> soldTicketIds = ConcurrentHashMap.newKeySet();

    // Вкупни бројачи
    static final AtomicInteger handled = new AtomicInteger(0);
    static final AtomicInteger sold = new AtomicInteger(0);
    static final AtomicInteger rejected = new AtomicInteger(0);
    static final AtomicInteger timeouts = new AtomicInteger(0);

    // Бројачи по категорија (индексирани 1..K)
    static AtomicInteger[] soldByCategory;
    static AtomicInteger[] rejectedByCategory;

    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);
        int K = sc.nextInt(), T = sc.nextInt(), C = sc.nextInt();

        soldByCategory = new AtomicInteger[K + 1];
        rejectedByCategory = new AtomicInteger[K + 1];
        for (int c = 1; c <= K; c++) {
            soldByCategory[c] = new AtomicInteger(0);
            rejectedByCategory[c] = new AtomicInteger(0);
        }

        List<Ticket> inputTickets = new ArrayList<>(T);
        for (int i = 0; i < T; i++) {
            int ticketId = sc.nextInt();
            int category = sc.nextInt();
            inputTickets.add(new Ticket(ticketId, category));
        }

        List<Customer> inputCustomers = new ArrayList<>(C);
        for (int i = 0; i < C; i++) {
            int customerId = sc.nextInt();
            int category = sc.nextInt();
            inputCustomers.add(new Customer(customerId, category));
        }

        // 1. 4 нишки: 2 за билети (write lock) и 2 за купувачи (BlockingQueue)
        Thread[] generators = new Thread[4];

        for (int k = 0; k < 2; k++) {
            final int start = k;
            generators[k] = new Thread(() -> {
                for (int i = start; i < inputTickets.size(); i += 2) {
                    Ticket t = inputTickets.get(i);
                    rwLock.writeLock().lock();
                    try {
                        allTickets.add(t);
                    } finally {
                        rwLock.writeLock().unlock();
                    }
                }
            });
        }

        for (int k = 0; k < 2; k++) {
            final int start = k;
            generators[2 + k] = new Thread(() -> {
                for (int i = start; i < inputCustomers.size(); i += 2) {
                    try {
                        customerQueue.put(inputCustomers.get(i));
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            });
        }

        for (Thread t : generators) t.start();
        for (Thread t : generators) t.join();

        // 2. ExecutorService со 3 каси
        ExecutorService executor = Executors.newFixedThreadPool(3);
        for (int i = 0; i < 3; i++) {
            executor.submit(() -> {
                Customer customer;
                while ((customer = customerQueue.poll()) != null) {
                    handled.incrementAndGet();
                    int cat = customer.category;

                    boolean locked = false;
                    try {
                        locked = salesLock.tryLock(2, TimeUnit.SECONDS);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }

                    if (!locked) {
                        timeouts.incrementAndGet();
                        rejected.incrementAndGet();
                        if (cat >= 1 && cat <= K) {
                            rejectedByCategory[cat].incrementAndGet();
                        }
                        continue;
                    }

                    try {
                        Ticket bestTicket = null;
                        rwLock.readLock().lock();
                        try {
                            for (Ticket t : allTickets) {
                                if (t.category == cat && !soldTicketIds.contains(t.id)) {
                                    if (bestTicket == null || t.id < bestTicket.id) {
                                        bestTicket = t;
                                    }
                                }
                            }
                        } finally {
                            rwLock.readLock().unlock();
                        }

                        if (bestTicket != null) {
                            soldTicketIds.add(bestTicket.id);
                            sold.incrementAndGet();
                            if (cat >= 1 && cat <= K) {
                                soldByCategory[cat].incrementAndGet();
                            }
                        } else {
                            rejected.incrementAndGet();
                            if (cat >= 1 && cat <= K) {
                                rejectedByCategory[cat].incrementAndGet();
                            }
                        }
                    } finally {
                        salesLock.unlock();
                    }
                }
            });
        }

        executor.shutdown();
        executor.awaitTermination(1, TimeUnit.MINUTES);

        // 5. Печатење на резултатот
        int[] freeByCategory = new int[K + 1];
        rwLock.readLock().lock();
        try {
            for (Ticket t : allTickets) {
                if (t.category >= 1 && t.category <= K && !soldTicketIds.contains(t.id)) {
                    freeByCategory[t.category]++;
                }
            }
        } finally {
            rwLock.readLock().unlock();
        }

        for (int c = 1; c <= K; c++) {
            System.out.printf("CATEGORY %d SOLD %d REJECTED %d FREE %d%n",
                    c, soldByCategory[c].get(), rejectedByCategory[c].get(), freeByCategory[c]);
        }

        int totalSold = sold.get();
        int doubleSold = totalSold - soldTicketIds.size();

        System.out.println("HANDLED " + handled.get());
        System.out.println("SOLD " + totalSold);
        System.out.println("REJECTED " + rejected.get());
        System.out.println("TIMEOUTS " + timeouts.get());
        System.out.println("DOUBLE_SOLD " + doubleSold);
    }
}
