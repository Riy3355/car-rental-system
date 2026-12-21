package model;

import java.io.Serializable;

public class Sedan extends Vehicle implements Serializable{
    private int trunkSize;

    public Sedan(String vehicleId, String plateNumber, int branchId, double dailyRate, String state, int trunkSize) {
        super(vehicleId, plateNumber, branchId, dailyRate, state);
        this.trunkSize = trunkSize;
    }

    public int getTrunkSize() { return trunkSize; }
    public void setTrunkSize(int trunkSize) { this.trunkSize = trunkSize; }
}
