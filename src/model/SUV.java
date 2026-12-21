package model;

public class SUV extends Vehicle {
    private int seats;
    private boolean is4wd;

    public SUV(String vehicleId, String plateNumber, int branchId, double dailyRate, String state, int seats, boolean is4wd) {
        super(vehicleId, plateNumber, branchId, dailyRate, state);
        this.seats = seats;
        this.is4wd = is4wd;
    }

    public int getSeats() { return seats; }
    public void setSeats(int seats) { this.seats = seats; }
    public boolean is4wd() { return is4wd; }
    public void set4wd(boolean is4wd) { this.is4wd = is4wd; }
}
