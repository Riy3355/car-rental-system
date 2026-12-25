package server;

import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import service.BranchService;
import service.CustomerService;
import service.FleetService;

public class RentalServer {
    public static void main(String[] args) {
        int port = 8000;

        FleetService fleetService = new FleetService();
        CustomerService customerService = new CustomerService();
        BranchService branchService = new BranchService();
        RequestRouter requestRouter = new RequestRouter(fleetService, customerService, branchService);

        ExecutorService pool = Executors.newFixedThreadPool(10);
        AtomicInteger clientNumber = new AtomicInteger(1);

        try (ServerSocket myServer = new ServerSocket(port)) {
            ServerLogger.info("Server is running on port " + port);

            while (true) {
                Socket clientSocket = myServer.accept();
                int currentNo = clientNumber.getAndIncrement();
                ServerLogger.info("Client #" + currentNo + " connected!");

                ClinetHandeler handeler = new ClinetHandeler(clientSocket, currentNo, requestRouter);
                pool.submit(handeler);
            }
        } catch (Exception e) {
            ServerLogger.error("Server error: " + e.getMessage());
        } finally {
            pool.shutdown();
        }
    }
}
