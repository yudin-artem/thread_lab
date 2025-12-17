package classes;
import java.util.Random;
import java.util.concurrent.BlockingDeque;

public class ClientGen implements Runnable {
    private BlockingDeque<ClientReq> queue;
    private Random rand = new Random();

    public ClientGen(BlockingDeque<ClientReq> queue) {
        this.queue = queue;
    }

    @Override
    public void run() {
        while (!Thread.currentThread().isInterrupted()) {
            // генероция заказов
            try{
                Point from = new Point(rand.nextInt(100), rand.nextInt(100));
                Point to = new Point(rand.nextInt(100), rand.nextInt(100));
                ClientReq req = new ClientReq(from, to);
                System.out.println("New request: " + req.id + ", start point: (" + req.start.x + ", " + req.start.y + ")");
                queue.put(req);
                Thread.sleep(2000 + rand.nextInt(2000));
            } catch (InterruptedException e){
                Thread.currentThread().interrupt();
                break;
            } catch (Exception e){
                System.err.println("Error ClientGen: " + e.getMessage());
            }
        }
    }
}
