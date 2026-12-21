package model;
import java.io.Serializable;
import java.time.LocalDate;
public abstract class Vehicle implements Serializable{
    private String vehicleId;
    private String plateNumber;
    private int branchId;
    private double dailyRate;
    private String state; // AVAILABLE, HELD, RENTED, MAINTENANCE

    public Vehicle(String vehicleId, String plateNumber, int branchId, double dailyRate, String state) {
        this.vehicleId = vehicleId;
        this.plateNumber = plateNumber;
        this.branchId = branchId;
        this.dailyRate = dailyRate;
        this.state = state;
    }

    public boolean isAvailable() {
        return "AVAILABLE".equalsIgnoreCase(state);
    }

    public double calculateRentalCost(int days) {
        return dailyRate * Math.max(0, days);
    }

    public String getVehicleId() { return vehicleId; }
    public void setVehicleId(String vehicleId) { this.vehicleId = vehicleId; }
    public String getPlateNumber() { return plateNumber; }
    public void setPlateNumber(String plateNumber) { this.plateNumber = plateNumber; }
    public int getBranchId() { return branchId; }
    public void setBranchId(int branchId) { this.branchId = branchId; }
    public double getDailyRate() { return dailyRate; }
    public void setDailyRate(double dailyRate) { this.dailyRate = dailyRate; }
    public String getState() { return state; }
    public void setState(String state) { this.state = state; }
}

