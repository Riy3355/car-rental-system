package model;
import java.io.Serializable;
import java.time.LocalDate;
public class Customer implements Serializable{
    private int customerId;
    private String name;
    private String licenseNo;
    private LocalDate licenseExpiry;

    public Customer(int customerId, String name, String licenseNo, LocalDate licenseExpiry) {
        this.customerId = customerId;
        this.name = name;
        this.licenseNo = licenseNo;
        this.licenseExpiry = licenseExpiry;
    }

    public boolean isLicenseValid(LocalDate onDate) {
        return licenseExpiry != null && !licenseExpiry.isBefore(onDate);
    }

    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getLicenseNo() { return licenseNo; }
    public void setLicenseNo(String licenseNo) { this.licenseNo = licenseNo; }
    public LocalDate getLicenseExpiry() { return licenseExpiry; }
    public void setLicenseExpiry(LocalDate licenseExpiry) { this.licenseExpiry = licenseExpiry; }
}



