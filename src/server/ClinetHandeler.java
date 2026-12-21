package server;
import java.io.DataInputStream;
import java.io.DataOutputStream;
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
DataInputStream in=new DataInputStream(clientSocket.getInputStream());
String msg=in.readUTF();
System.out.println("Client #" + clientNo + " sent: " + msg);

DataOutputStream out=new DataOutputStream(clientSocket.getOutputStream());
out.writeUTF("Welcome Client #" + clientNo + "! Server got: " + msg);
out.flush();
clientSocket.close();
        }catch(Exception e){
   System.out.println("Client #" + clientNo + " error: " + e.getMessage());
        }

    }

}
