package client;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import server.Request;
import server.Response;
public class ConcurrencyTest {
    public static void main(String[] args) throws InterruptedException {
        Runnable taskRunnable=()->{
            try{
  Socket s = new Socket("localhost", 8000);
                ObjectOutputStream out = new ObjectOutputStream(s.getOutputStream());
                out.flush();
                ObjectInputStream in = new ObjectInputStream(s.getInputStream());

                Request req = new Request("HOLD_VEHICLE");
                req.put("vehicleId", "V001");
                out.writeObject(req);
                out.flush();
                Response res=(Response) in.readObject();
                  System.out.println(Thread.currentThread().getName() + " -> " + res.isSuccess() + " : " + res.getMessage());
                  s.close();
            } catch (Exception e) {
                System.out.println(e.getMessage());
            }
 
        };
         Thread t1 = new Thread(taskRunnable, "Clerk-1");
        Thread t2 = new Thread(taskRunnable, "Clerk-2");
        Thread t3 = new Thread(taskRunnable, "Clerk-3");
        Thread t4 = new Thread(taskRunnable, "Clerk-4");
        Thread t5 = new Thread(taskRunnable, "Clerk-5");
        t1.start();t2.start();t3.start();t4.start();t5.start();
         t1.join();t2.join();t3.join();t4.join();t5.join();
         System.out.println("Concurrency Test finished !");
    }
}
