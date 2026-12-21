
package server;

import java.io.DataInputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;


public class RentalServer{
public static void main(String[] args) {
    int port=8000;
    try {
        ExecutorService pool = Executors.newFixedThreadPool(10);
        ServerSocket myServer=new ServerSocket(port);
        System.out.println("server is running in "+ port);
       int clinetNumber=1;
    while (true) {
          Socket clinetServer=myServer.accept();
            System.out.println("Client #" + clinetNumber + " connected!");
       
        ClinetHandeler handeler=new ClinetHandeler(clinetServer,clinetNumber);
        pool.submit(handeler);
        clinetNumber++;
    }
    } catch (Exception e) {
        System.out.println(e);
    }

}
}