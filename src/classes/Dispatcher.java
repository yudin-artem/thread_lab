package classes;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingDeque;
import java.util.concurrent.locks.ReentrantLock;

public class Dispatcher implements Runnable {
    private BlockingDeque<ClientReq> queue;
    private List<TaxiCar> taxiList;
    private final ReentrantLock lock = new ReentrantLock();


    public Dispatcher(BlockingDeque<ClientReq> queue, List<TaxiCar> taxiList) {
        this.queue = queue;
        this.taxiList = taxiList;
    }

    @Override
    public void run() {
        while (!Thread.currentThread().isInterrupted()) {
            lock.lock();
            try {
                try {
                    ClientReq req = queue.take();

                    // вычисление лучшего из доступного такси
                    TaxiCar taxi = null;
                    long minDist = Integer.MAX_VALUE;
                    for (TaxiCar el : taxiList) {
                        if (el.getIsFree()) {
                            long dist = el.distanceToPoint(req.start);
                            if (dist < minDist) {
                                minDist = dist;
                                taxi = el;
                            }
                        }
                    }

                    // установка заказа для такси
                    if (taxi != null) {
                        taxi.setRequest(req);
                    } else {
                        queue.offerFirst(req);
                        Thread.sleep(500);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                } catch (Exception e) {
                    System.err.println("Error dispatcher: " + e.getMessage());
                }
            } finally { lock.unlock(); }
        }
    }

}
