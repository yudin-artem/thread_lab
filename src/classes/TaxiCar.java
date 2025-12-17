package classes;

import java.util.concurrent.locks.ReentrantLock;

public class TaxiCar implements Runnable {
    private static int next_id = 1; // внутренний счетчик id
    private final int id;
    private volatile Point position; // нынешняя позиция
    private volatile boolean isFree = true;
    private long rideSimulationDelay = 100; // задержка для симуляции поездки
    private volatile ClientReq request = null;
    private ReentrantLock lock = new ReentrantLock();


    public TaxiCar(){
        this.position = new Point(0, 0);
        this.id = next_id++;
    }

    public TaxiCar(Point initialPosition) {
        this.position = initialPosition;
        this.id = next_id++;
    }

    public long distanceToPoint(Point to){
        return Math.round(Math.sqrt(Math.pow(to.x - position.x, 2) + Math.pow(to.y - position.y, 2)));
    }

    // симуляция поездки к точке to
    public void goToPoint(Point to) {
        long dist =  distanceToPoint(to);
        try {
            Thread.sleep(rideSimulationDelay * dist);
            setPosition(to);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (Exception e) {
            System.err.println("Error taxi " + this.id + ": " + e.getMessage());
        }
    }

    // установить заказ для машины
    public void setRequest(ClientReq request) {
        lock.lock();
        try {
            if (!isFree) {
                return;
            }
            isFree = false;
            this.request = request;
        } finally { lock.unlock(); }
    }

    // выполнить заказ
    public void makeReq() {
        try {
            setBusy();

            System.out.println("Taxi " + this.id + " got req: " + request.id + ", curent point:(" + position.x + ", " + position.y + ")");
            goToPoint(request.start);

            System.out.println("Taxi " + this.id + " pick up passenger at req: " + request.id);
            goToPoint(request.end);


            System.out.println("Taxi " + this.id + " ended req: " + request.id + ", curent point:(" + position.x + ", " + position.y + ")");
        } catch (Exception e) {
            System.err.println("Error Taxi " + this.id + ": " + e.getMessage());
        } finally { setFree(); }
    }

    public int getId() {
        return id;
    }

    public Point getPosition() {
        return position;
    }

    public void setPosition(Point position) {
        this.position = position;
    }

    public boolean getIsFree() {
        return isFree;
    }

    public void setFree() {
        this.isFree = true;
    }

    public void setBusy() {
        this.isFree = false;
    }


    @Override
    public void run() {
        while (!Thread.currentThread().isInterrupted()) {
            lock.lock();
            try {
                if (this.request != null) {
                    makeReq();
                    this.request = null;
                }
            } catch (Exception e) {
                System.err.println("Error taxi " + this.id + ": "  + e.getMessage());
            }
            finally {
                lock.unlock();
            }
        }
    }
}
