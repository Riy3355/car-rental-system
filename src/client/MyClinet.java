package client;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.net.Socket;
public class MyClinet {
   public static void main(String[] args) {
    try {
        Socket s=new Socket("localhost",8000);
        DataOutputStream out=new DataOutputStream(s.getOutputStream());
        out.writeUTF("iwant to connect");
          out.flush();
    DataInputStream in=new DataInputStream(s.getInputStream());
    System.out.println(in.readUTF());
          out.close();
          s.close();
          System.out.println("Message sent successfully!");
    } catch (Exception e) {
        System.out.println(e);
    }

   }
}
