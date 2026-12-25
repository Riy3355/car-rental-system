package client;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;
import model.Branch;
import model.Customer;
import model.SUV;
import model.Sedan;
import model.Vehicle;
import server.Request;
import server.Response;

public class ApiTester {
    private static final String HOST = "localhost";
    private static final int PORT = 8000;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.println("\n===== Car Rental API Tester =====");
            System.out.println("1. Add Branch         (ADD_BRANCH)");
            System.out.println("2. List Branches      (GET_BRANCHES)");
            System.out.println("3. Add Vehicle        (ADD_VEHICLE)");
            System.out.println("4. List Vehicles      (GET_VEHICLES)");
            System.out.println("5. Add Customer       (ADD_CUSTOMER)");
            System.out.println("6. List Customers     (GET_CUSTOMERS)");
            System.out.println("7. Hold Vehicle       (HOLD_VEHICLE)");
            System.out.println("8. Confirm Rental     (CONFIRM_RENTAL)");
            System.out.println("9. Return Vehicle     (RETURN_VEHICLE)");
            System.out.println("10. Inspect Vehicle   (COMPLETE_INSPECTION)");
            System.out.println("0. Exit");
            System.out.print("Choose option: ");

            String choice = scanner.nextLine().trim();
            if ("0".equals(choice)) {
                System.out.println("Bye!");
                break;
            }

            try {
                switch (choice) {
                    case "1": {
                        System.out.print("Branch name: ");
                        String name = scanner.nextLine();
                        System.out.print("City: ");
                        String city = scanner.nextLine();
                        Request req = new Request("ADD_BRANCH");
                        req.put("name", name);
                        req.put("city", city);
                        printResponse(send(req));
                        break;
                    }
                    case "2": {
                        Response res = send(new Request("GET_BRANCHES"));
                        printResponse(res);
                        if (res.isSuccess() && res.getData() instanceof List) {
                            for (Object o : (List<?>) res.getData()) {
                                Branch b = (Branch) o;
                                System.out.println("  - #" + b.getBranchId() + " | " + b.getName() + " (" + b.getCity() + ")");
                            }
                        }
                        break;
                    }
                    case "3": {
                        System.out.print("Vehicle ID (e.g. V001): ");
                        String id = scanner.nextLine().trim();
                        System.out.print("Plate number (e.g. LY-1234): ");
                        String plate = scanner.nextLine().trim();
                        System.out.print("Branch ID (e.g. 1): ");
                        int branchId = Integer.parseInt(scanner.nextLine().trim());
                        System.out.print("Daily rate (e.g. 50): ");
                        double rate = Double.parseDouble(scanner.nextLine().trim());
                        System.out.print("Type (SEDAN / SUV): ");
                        String type = scanner.nextLine().trim().toUpperCase();

                        Vehicle v;
                        if ("SUV".equals(type)) {
                            System.out.print("Seats (e.g. 7): ");
                            int seats = Integer.parseInt(scanner.nextLine().trim());
                            System.out.print("Is 4WD (true/false): ");
                            boolean is4wd = Boolean.parseBoolean(scanner.nextLine().trim());
                            v = new SUV(id, plate, branchId, rate, "AVAILABLE", seats, is4wd);
                        } else {
                            System.out.print("Trunk size (e.g. 450): ");
                            int trunk = Integer.parseInt(scanner.nextLine().trim());
                            v = new Sedan(id, plate, branchId, rate, "AVAILABLE", trunk);
                        }

                        Request req = new Request("ADD_VEHICLE");
                        req.put("vehicle", v);
                        printResponse(send(req));
                        break;
                    }
                    case "4": {
                        Response res = send(new Request("GET_VEHICLES"));
                        printResponse(res);
                        if (res.isSuccess() && res.getData() instanceof List) {
                            for (Object o : (List<?>) res.getData()) {
                                Vehicle v = (Vehicle) o;
                                System.out.println("  - " + v.getVehicleId() + " | " + v.getPlateNumber()
                                        + " | Branch #" + v.getBranchId()
                                        + " | $" + v.getDailyRate()
                                        + " | State: " + v.getState());
                            }
                        }
                        break;
                    }
                    case "5": {
                        System.out.print("Customer name: ");
                        String name = scanner.nextLine();
                        System.out.print("License No (e.g. LIC-1001): ");
                        String lic = scanner.nextLine().trim();
                        System.out.print("License expiry (YYYY-MM-DD, e.g. 2028-05-01): ");
                        LocalDate expiry = LocalDate.parse(scanner.nextLine().trim());

                        Request req = new Request("ADD_CUSTOMER");
                        req.put("name", name);
                        req.put("licenseNo", lic);
                        req.put("licenseExpiry", expiry);
                        printResponse(send(req));
                        break;
                    }
                    case "6": {
                        Response res = send(new Request("GET_CUSTOMERS"));
                        printResponse(res);
                        if (res.isSuccess() && res.getData() instanceof List) {
                            for (Object o : (List<?>) res.getData()) {
                                Customer c = (Customer) o;
                                System.out.println("  - #" + c.getCustomerId() + " | " + c.getName()
                                        + " | Lic: " + c.getLicenseNo() + " (exp: " + c.getLicenseExpiry() + ")");
                            }
                        }
                        break;
                    }
                    case "7": {
                        System.out.print("Vehicle ID to hold: ");
                        String id = scanner.nextLine().trim();
                        Request req = new Request("HOLD_VEHICLE");
                        req.put("vehicleId", id);
                        printResponse(send(req));
                        break;
                    }
                    case "8": {
                        System.out.print("Vehicle ID (must be HELD): ");
                        String id = scanner.nextLine().trim();
                        System.out.print("Customer ID (e.g. 1): ");
                        int custId = Integer.parseInt(scanner.nextLine().trim());
                        System.out.print("Start date (YYYY-MM-DD): ");
                        LocalDate start = LocalDate.parse(scanner.nextLine().trim());
                        System.out.print("End date (YYYY-MM-DD): ");
                        LocalDate end = LocalDate.parse(scanner.nextLine().trim());

                        Request req = new Request("CONFIRM_RENTAL");
                        req.put("vehicleId", id);
                        req.put("customerId", custId);
                        req.put("startDate", start);
                        req.put("endDate", end);
                        printResponse(send(req));
                        break;
                    }
                    case "9": {
                        System.out.print("Vehicle ID to return: ");
                        String id = scanner.nextLine().trim();
                        Request req = new Request("RETURN_VEHICLE");
                        req.put("vehicleId", id);
                        printResponse(send(req));
                        break;
                    }
                    case "10": {
                        System.out.print("Vehicle ID in MAINTENANCE: ");
                        String id = scanner.nextLine().trim();
                        System.out.print("Passed inspection? (true/false): ");
                        boolean passed = Boolean.parseBoolean(scanner.nextLine().trim());
                        System.out.print("Notes: ");
                        String notes = scanner.nextLine();

                        Request req = new Request("COMPLETE_INSPECTION");
                        req.put("vehicleId", id);
                        req.put("passed", passed);
                        req.put("notes", notes);
                        printResponse(send(req));
                        break;
                    }
                    default:
                        System.out.println("Invalid choice.");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
        scanner.close();
    }

    private static Response send(Request req) throws Exception {
        try (Socket s = new Socket(HOST, PORT);
             ObjectOutputStream out = new ObjectOutputStream(s.getOutputStream())) {
            out.flush();
            ObjectInputStream in = new ObjectInputStream(s.getInputStream());
            out.writeObject(req);
            out.flush();
            return (Response) in.readObject();
        }
    }

    private static void printResponse(Response res) {
        System.out.println("-> Success: " + res.isSuccess());
        System.out.println("-> Message: " + res.getMessage());
    }
}
