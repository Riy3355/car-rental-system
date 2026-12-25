package server;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

public class ClinetHandeler implements Runnable {
    private final Socket clientSocket;
    private final int clientNo;
    private final RequestRouter router;

    public ClinetHandeler(Socket clientSocket, int clientNo, RequestRouter router) {
        this.clientSocket = clientSocket;
        this.clientNo = clientNo;
        this.router = router;
    }

    @Override
    public void run() {
        try {
            ObjectOutputStream out = new ObjectOutputStream(clientSocket.getOutputStream());
            out.flush();
            ObjectInputStream in = new ObjectInputStream(clientSocket.getInputStream());

            Request req = (Request) in.readObject();
            ServerLogger.info("Client #" + clientNo + " action: " + req.getAction());

            Response res = router.route(req);

            out.writeObject(res);
            out.flush();
            clientSocket.close();
        } catch (Exception e) {
            ServerLogger.error("Client #" + clientNo + " error: " + e.getMessage());
        }
    }
}
