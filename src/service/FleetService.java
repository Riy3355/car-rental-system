package service;

import dao.InspectionDAO;
import dao.RentalDAO;
import dao.VehicleDAO;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import model.SUV;
import model.Sedan;
import model.Vehicle;
import model.VehicleNotAvailableException;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import model.DriverLicenseInvalidException;
import model.InspectionRecord;
import model.InvalidRentalPeriodException;
import model.Rental;

public class FleetService {
    private VehicleDAO vehicleDAO=new VehicleDAO();
    private RentalDAO rentalDAO=new RentalDAO();
    private InspectionDAO inspectionDAO=new InspectionDAO();
    private CustomerService customerService=new CustomerService();
    private ConcurrentHashMap<String,Object> concurrentHashMap=new ConcurrentHashMap<>();


   private Object getLock(String vehicleId) {
    return concurrentHashMap.computeIfAbsent(vehicleId, id -> new Object());
}

      public void addVehicle(Vehicle v) throws SQLException {
        if (v == null || v.getVehicleId() == null || v.getVehicleId().trim().isEmpty()) {
            throw new IllegalArgumentException("Vehicle ID is required!");
        }
        if (v.getPlateNumber() == null || v.getPlateNumber().trim().isEmpty()) {
            throw new IllegalArgumentException("Plate number is required!");
        }
        if (v.getDailyRate() <= 0) {
            throw new IllegalArgumentException("Daily rate must be greater than 0!");
        }
        if (v.getState() == null || v.getState().trim().isEmpty()) {
            v.setState("AVAILABLE");
        }

        vehicleDAO.insert(v);
    }
    
    public List<Vehicle> getAllVehicles() throws SQLException {
        return vehicleDAO.findAll();
    }

   
    public Vehicle getVehicleById(String vehicleId) throws SQLException {
        return vehicleDAO.findById(vehicleId);
    }

    // Hold Vehicles
    public Vehicle holdVehicle(String vehicleId) throws SQLException, VehicleNotAvailableException {
        if (vehicleId == null || vehicleId.trim().isEmpty()) {
            throw new IllegalArgumentException("Vehicle ID is required!");
        }


                String id = vehicleId.trim();
        Object lock = getLock(id);
    synchronized(lock){
Vehicle car= vehicleDAO.findById(id);
  if (car == null) {
                throw new VehicleNotAvailableException("Vehicle not found: " + id);
            }

    boolean update=vehicleDAO.updateStateIfCurrent(id, "AVAILABLE", "HELD")  ;
    if(!update){
          throw new VehicleNotAvailableException(
                    "Vehicle " + id + " is not available! Current state: " + car.getState()
                );
    }  
    car.setState("HELD");    
    return car;
    }

    }
//Retarnal
       public Rental confirmRental(String vehicleId, int customerId, LocalDate startDate, LocalDate endDate)
            throws SQLException, VehicleNotAvailableException,
                   InvalidRentalPeriodException, DriverLicenseInvalidException {

                       if (vehicleId == null || vehicleId.trim().isEmpty()) {
            throw new IllegalArgumentException("Vehicle ID is required!");
        }

        if (startDate == null || endDate == null || endDate.isBefore(startDate)) {
            throw new InvalidRentalPeriodException("End date cannot be before start date!");
        }
    customerService.validateCustomerForRental(customerId, endDate);
    String id=vehicleId.trim();
    Object lock=getLock(id);
    synchronized(lock){
            Vehicle car = vehicleDAO.findById(id);
            if (car == null) {
                throw new VehicleNotAvailableException("Vehicle not found: " + id);
            }
      int days = (int) ChronoUnit.DAYS.between(startDate, endDate) + 1;        
      double totalCost=car.calculateRentalCost(days);

      Rental rental=new Rental(0, vehicleId, customerId, startDate, endDate, totalCost, "ACTIVE");
               boolean confirmed = rentalDAO.confirmRentalTransaction(rental);
            if (!confirmed) {
                throw new VehicleNotAvailableException(
                    "Vehicle " + id + " must be HELD before confirming rental! Current state: " + car.getState()
                );
            }
           
              return rental;
    }

                   }

       public Vehicle returnToMaintenance(String vehicleId) throws SQLException, VehicleNotAvailableException {
        if (vehicleId == null || vehicleId.trim().isEmpty()) {
            throw new IllegalArgumentException("Vehicle ID is required!");
        }

        String id = vehicleId.trim();
        Object lock = getLock(id);

        synchronized (lock) {
            Vehicle car = vehicleDAO.findById(id);
            if (car == null) {
                throw new VehicleNotAvailableException("Vehicle not found: " + id);
            }

          
            boolean updated = rentalDAO.returnVehicleTransaction(id);
            if (!updated) {
                throw new VehicleNotAvailableException(
                    "Vehicle " + id + " is not currently RENTED! Current state: " + car.getState()
                );
            }

            car.setState("MAINTENANCE");
            return car;
        }
    }


    public InspectionRecord completeInspection(String vehicleId, boolean passed, String notes)
            throws SQLException, VehicleNotAvailableException {
        if (vehicleId == null || vehicleId.trim().isEmpty()) {
            throw new IllegalArgumentException("Vehicle ID is required!");
        }

        String id = vehicleId.trim();
        Object lock = getLock(id);

        synchronized (lock) {
            Vehicle car = vehicleDAO.findById(id);
            if (car == null) {
                throw new VehicleNotAvailableException("Vehicle not found: " + id);
            }
            if(!"MAINTENANCE".equalsIgnoreCase(car.getState())){
                            throw new VehicleNotAvailableException(
                    "Vehicle " + id + " must be in MAINTENANCE to inspect! Current state: " + car.getState()
                );
            }

            InspectionRecord inspectionRecord=new InspectionRecord(0, vehicleId, LocalDate.now(), notes, passed);
            inspectionDAO.insert(inspectionRecord);
            if(passed){
                vehicleDAO.updateStateIfCurrent(vehicleId,"MAINTENANCE", "AVAILABLE");
                car.setState("AVAILABLE");
            }
            return  inspectionRecord;
            }
          
        }
}
