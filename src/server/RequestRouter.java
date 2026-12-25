package server;

import java.time.LocalDate;
import model.Vehicle;
import service.BranchService;
import service.CustomerService;
import service.FleetService;

public class RequestRouter {
    private final FleetService fleetService;
    private final CustomerService customerService;
    private final BranchService branchService;

    public RequestRouter(FleetService fleetService,
            CustomerService customerService,
            BranchService branchService) {
        this.fleetService = fleetService;
        this.customerService = customerService;
        this.branchService = branchService;
    }

    public Response route(Request req) {
        try {
            switch (req.getAction()) {
                case "GET_VEHICLES":
                    return new Response(true, "Vehicles loaded", fleetService.getAllVehicles());
                case "GET_VEHICLE":
                    return new Response(true, "Vehicle loaded",
                            fleetService.getVehicleById((String) req.get("vehicleId")));
                case "ADD_VEHICLE":
                    fleetService.addVehicle((Vehicle) req.get("vehicle"));
                    return new Response(true, "Vehicle added", null);

                case "HOLD_VEHICLE":
                    return new Response(true, "Vehicle held successfully",
                            fleetService.holdVehicle((String) req.get("vehicleId")));

                case "CONFIRM_RENTAL":
                    return new Response(true, "Rental confirmed",
                            fleetService.confirmRental(
                                    (String) req.get("vehicleId"),
                                    (int) req.get("customerId"),
                                    (LocalDate) req.get("startDate"),
                                    (LocalDate) req.get("endDate")));

                case "RETURN_VEHICLE":
                    return new Response(true, "Vehicle moved to maintenance",
                            fleetService.returnToMaintenance((String) req.get("vehicleId")));

                case "COMPLETE_INSPECTION":
                    return new Response(true, "Inspection recorded",
                            fleetService.completeInspection(
                                    (String) req.get("vehicleId"),
                                    (boolean) req.get("passed"),
                                    (String) req.get("notes")));

                // ===== Customers =====
                case "GET_CUSTOMERS":
                    return new Response(true, "Customers loaded", customerService.findall());

                case "ADD_CUSTOMER":
                    return new Response(true, "Customer added",
                            customerService.addCustomer(
                                    (String) req.get("name"),
                                    (String) req.get("licenseNo"),
                                    (LocalDate) req.get("licenseExpiry")));

                case "FIND_BY_LICENSE":
                    return new Response(true, "Customer found",
                            customerService.findBylicense((String) req.get("licenseNo")));

                // ===== Branches =====
                case "GET_BRANCHES":
                    return new Response(true, "Branches loaded", branchService.getAllbranch());

                case "ADD_BRANCH":
                    branchService.addBranch((String) req.get("name"), (String) req.get("city"));
                    return new Response(true, "Branch added", null);

                case "UPDATE_BRANCH":
                    branchService.updateBranch(
                            (int) req.get("id"),
                            (String) req.get("name"),
                            (String) req.get("city"));
                    return new Response(true, "Branch updated", null);
                default:
                    return new Response(false, "Unknown action: " + req.getAction(), null);
            }
        } catch (Exception e) {
            ServerLogger.error("Action [" + req.getAction() + "] failed: " + e.getMessage());
            return new Response(false, e.getMessage(), null);
        }

    }
}
