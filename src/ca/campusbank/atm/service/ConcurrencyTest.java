
package ca.campusbank.atm.service;

import java.math.BigDecimal;
import java.util.concurrent.CountDownLatch;

public class ConcurrencyTest {

    public static void main(String[] args) throws Exception {

        AtmService service = new AtmService();

        int accountId = 1;
        BigDecimal amount = new BigDecimal("800.00");

        BigDecimal startingBalance =
                service.getAccount(accountId).getBalance();

        System.out.println("Starting balance: $" + startingBalance);

        if (startingBalance.compareTo(amount) < 0 ||
                startingBalance.compareTo(amount.multiply(
                        new BigDecimal("2"))) >= 0) {
            System.out.println("Test requires a balance from "
                    + "$800.00 to $1599.99.");
            return;
        }

        CountDownLatch start = new CountDownLatch(1);

        Runnable task = new Runnable() {
            @Override
            public void run() {

                try {
                    start.await();

                    service.withdraw(accountId, amount);

                    System.out.println(
                            Thread.currentThread().getName()
                            + ": Withdrawal successful");

                } catch (Exception e) {

                    System.out.println(
                            Thread.currentThread().getName()
                            + ": " + e.getMessage());
                }
            }
        };

        Thread t1 = new Thread(task, "ATM 1");
        Thread t2 = new Thread(task, "ATM 2");

        t1.start();
        t2.start();

        start.countDown();

        t1.join();
        t2.join();

        System.out.println("Final balance: $"
				+ service.getAccount(accountId).getBalance());
	}
}
