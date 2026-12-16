package task3;

import task2.Order;

import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class ShoeWarehouse {
    public static final List<String> PRODUCT_TYPES = List.of(
            "Nike", "Adidas", "Puma", "New Balance", "Reebok"
    );

    private static final int MAX_CAPACITY = 5;
    private final Queue<Order> orders = new LinkedList<>();
    private final ExecutorService fulfillmentService = Executors.newFixedThreadPool(3);

    public synchronized void receiveOrder(Order order) {
        while (orders.size() >= MAX_CAPACITY) {
            try {
                wait();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }

        orders.add(order);
        System.out.println("Поступил заказ: " + order + " | В очереди: " + orders.size());
        notifyAll();

        // сразу кидаем задачу на обработку в пул склада
        fulfillmentService.submit(this::fulfillOrder);
    }

    public synchronized Order fulfillOrder() {
        while (orders.isEmpty()) {
            try {
                wait();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return null;
            }
        }

        Order order = orders.poll();
        System.out.println(Thread.currentThread().getName() + " обработал: " + order + " | В очереди: " + orders.size());
        notifyAll();
        return order;
    }

    public void shutdown() throws InterruptedException {
        fulfillmentService.shutdown();
        if (!fulfillmentService.awaitTermination(1, TimeUnit.MINUTES)) {
            fulfillmentService.shutdownNow();
        }
    }
}