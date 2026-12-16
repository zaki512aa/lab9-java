package task2;

import java.util.Random;

public class Main {
    public static void main(String[] args) throws InterruptedException {
        ShoeWarehouse warehouse = new ShoeWarehouse();
        int totalOrders = 15; // кратно 5
        int consumerCount = totalOrders / 5;

        Thread producer = new Thread(() -> {
            Random random = new Random();
            for (int i = 1; i <= totalOrders; i++) {
                String type = ShoeWarehouse.PRODUCT_TYPES.get(
                        random.nextInt(ShoeWarehouse.PRODUCT_TYPES.size())
                );
                int qty = random.nextInt(5) + 1;
                warehouse.receiveOrder(new Order(i, type, qty));
            }
        }, "Producer");

        Thread[] consumers = new Thread[consumerCount];
        for (int i = 0; i < consumerCount; i++) {
            consumers[i] = new Thread(() -> {
                for (int j = 0; j < 5; j++) {
                    warehouse.fulfillOrder();
                }
            }, "Consumer-" + (i + 1));
        }

        producer.start();
        for (Thread consumer : consumers) {
            consumer.start();
        }

        producer.join();
        for (Thread consumer : consumers) {
            consumer.join();
        }

        System.out.println("Все заказы обработаны.");
    }
}