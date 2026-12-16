package task2;

import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

public class ShoeWarehouse {
    public static final List<String> PRODUCT_TYPES = List.of(
            "Nike", "Adidas", "Puma", "New Balance", "Reebok"
    );

    private static final int MAX_CAPACITY = 5;
    private final Queue<Order> orders = new LinkedList<>();

    public synchronized void receiveOrder(Order order) {
        // ждем, если склад заполнен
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
    }

    public synchronized Order fulfillOrder() {
        // ждем, если заказов нет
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
}