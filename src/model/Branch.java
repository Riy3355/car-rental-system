package model;
import java.io.Serializable;
import java.time.LocalDate;
public class Branch implements Serializable{
    private int branchId;
    private String name;
    private String city;

    public Branch(int branchId, String name, String city) {
        this.branchId = branchId;
        this.name = name;
        this.city = city;
    }

    public int getBranchId() { return branchId; }
    public void setBranchId(int branchId) { this.branchId = branchId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
}
