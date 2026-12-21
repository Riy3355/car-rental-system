package server;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
public class ClinetHandeler implements Runnable {
        private Socket clientSocket;
    private int clientNo;

    public ClinetHandeler(Socket clientSocket, int clientNo) {
        this.clientSocket = clientSocket;
        this.clientNo = clientNo;
    }
    @Override
    public void run(){
        try{
ObjectOutputStream out = new ObjectOutputStream(clientSocket.getOutputStream());
out.flush();
ObjectInputStream in = new ObjectInputStream(clientSocket.getInputStream());
Request req=(Request) in.readObject();
System.out.println("Client #" + clientNo + " action: " + req.getAction());
Response res=new Response(true,"Server received: " + req.getAction(), null);
out.writeObject(res);
out.flush();
clientSocket.close();
        }catch(Exception e){
   System.out.println("Client #" + clientNo + " error: " + e.getMessage());
        }
    }

}
