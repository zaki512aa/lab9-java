package task3;

import task2.Order;

import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class Main {
    public static void main(String[] args) throws InterruptedException {
        ShoeWarehouse warehouse = new ShoeWarehouse();
        ExecutorService orderExecutor = Executors.newFixedThreadPool(2);
        Random random = new Random();
        int totalOrders = 15;

        for (int i = 1; i <= totalOrders; i++) {
            int orderId = i;
            String type = ShoeWarehouse.PRODUCT_TYPES.get(
                    random.nextInt(ShoeWarehouse.PRODUCT_TYPES.size())
            );
            int qty = random.nextInt(5) + 1;
            Order order = new Order(orderId, type, qty);

            orderExecutor.submit(() -> warehouse.receiveOrder(order));
        }

        // сначала ждем, пока все заказы отправятся на склад
        orderExecutor.shutdown();
        if (!orderExecutor.awaitTermination(1, TimeUnit.MINUTES)) {
            orderExecutor.shutdownNow();
        }

        // потом закрываем пул обработки внутри склада
        warehouse.shutdown();
        System.out.println("Все заказы обработаны (ExecutorService).");
    }
}