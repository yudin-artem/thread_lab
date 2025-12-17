package classes;

import java.time.LocalDateTime;

// класс заказа
public class ClientReq {
    private static int next_id = 1;
    public int id;
    public Point start;
    public Point end;
    public LocalDateTime timestamp;

    ClientReq(Point start, Point end) {
        this.id = next_id++;
        this.start = start;
        this.end = end;
        this.timestamp = LocalDateTime.now();
    }


}
