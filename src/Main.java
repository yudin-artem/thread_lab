import classes.*;

import java.util.concurrent.*;
import java.util.ArrayList;
import java.util.Random;

public class Main {
    public static void main(String[] args) {
        try {
            // задание начальных переменных
            Random rand = new Random();
            int taxiNumber = 3;
            long simulationTime = 30;

            // создание структур данных для взаимодействия
            BlockingDeque<ClientReq> reqQueue = new LinkedBlockingDeque<>();
            ArrayList<TaxiCar> taxiList = new ArrayList<>();
            ExecutorService executor = Executors.newFixedThreadPool(taxiNumber);

            // заполнение thread pull
            try {
                for (int i = 0; i < taxiNumber; i++) {
                    TaxiCar taxi = new TaxiCar(new Point(rand.nextInt(100), rand.nextInt(100)));
                    taxiList.add(taxi);
                    executor.submit(taxi);
                }
            } catch (IllegalArgumentException e) {
                System.err.println("Tread pull creation error: " + e.getMessage());
            }

            // создание потоков с классами
            ClientGen clientGen = new ClientGen(reqQueue);
            Thread genThread = new Thread(clientGen);
            genThread.start();

            Dispatcher dispatcher = new Dispatcher(reqQueue, taxiList);
            Thread dispatcherThread = new Thread(dispatcher);
            dispatcherThread.start();

            // работа проекта в течении simulationTime секунд
            Thread.sleep(simulationTime * 1000);

            // Остановка
            genThread.interrupt();
            dispatcherThread.interrupt();

            executor.shutdownNow();

            executor.awaitTermination(5, TimeUnit.SECONDS);

            System.out.println("\nuncompleted requests: ");
            while(!reqQueue.isEmpty()) {
                ClientReq req = reqQueue.poll();
                System.out.print(req.id + " ");
            }

        } catch (InterruptedException e) {
            System.err.println("Tread error: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        }
    }
}