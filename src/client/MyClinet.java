package client;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import server.Request;
import server.Response;
public class MyClinet {
   public static void main(String[] args) {
    try {
        Socket s=new Socket("localhost",8000);
        ObjectOutputStream out=new ObjectOutputStream(s.getOutputStream());
     Request req=new Request("HOLD_VEHICLE");
     req.put("vehicleId","V001");
     out.writeObject(req);
          out.flush();
    ObjectInputStream in=new ObjectInputStream(s.getInputStream());
Response res=(Response) in.readObject();
  System.out.println("Success: " + res.isSuccess());
  System.out.println("Message: " + res.getMessage());
          s.close();
          System.out.println("Message sent successfully!");
    } catch (Exception e) {
        System.out.println(e);
    }

   }
}
