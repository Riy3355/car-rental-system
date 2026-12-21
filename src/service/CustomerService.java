package service;

import dao.CustomerDAO;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import model.Customer;
import model.DriverLicenseInvalidException;

public class CustomerService {
    private CustomerDAO customerDAO = new CustomerDAO();

    // Add customer with name & driver license validation
    public Customer addCustomer(String name, String licenseNo, LocalDate licenseExpiry)
            throws SQLException, DriverLicenseInvalidException {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Customer name is required!");
        }
        if (licenseNo == null || licenseNo.trim().isEmpty()
                || licenseExpiry == null
                || licenseExpiry.isBefore(LocalDate.now())) {
            throw new DriverLicenseInvalidException("Driver license is invalid or expired!");
        }

        Customer customer = new Customer(0, name.trim(), licenseNo.trim(), licenseExpiry);
        customerDAO.insert(customer);
        return customer;
    }

    public Customer findbyid(int id) throws SQLException {
        return customerDAO.findById(id);
    }

    public List<Customer> findall() throws SQLException {
        return customerDAO.findAll();
    }

    public Customer findBylicense(String licenseNo)
            throws SQLException, DriverLicenseInvalidException {
        if (licenseNo == null || licenseNo.trim().isEmpty()) {
            throw new DriverLicenseInvalidException("License number is required!");
        }

        Customer customer = customerDAO.findByLicenseNo(licenseNo.trim());
        if (customer == null || !customer.isLicenseValid(LocalDate.now())) {
            throw new DriverLicenseInvalidException("License not found or expired!");
        }

        return customer;
    }

    public void update(int id, String name, String licenseNo, LocalDate licenseExpiry)
            throws SQLException, DriverLicenseInvalidException {
        if (id <= 0) {
            throw new IllegalArgumentException("Invalid customer id!");
        }

        boolean hasName = (name != null && !name.trim().isEmpty());
        boolean hasLicenseNo = (licenseNo != null && !licenseNo.trim().isEmpty());
        boolean hasExpiry = (licenseExpiry != null);

        if (!hasName && !hasLicenseNo && !hasExpiry) {
            throw new IllegalArgumentException("Provide at least one valid field to update!");
        }
        if (licenseNo != null && licenseNo.trim().isEmpty()) {
            throw new DriverLicenseInvalidException("License number cannot be blank!");
        }
        if (hasExpiry && licenseExpiry.isBefore(LocalDate.now())) {
            throw new DriverLicenseInvalidException("New license expiry date cannot be in the past!");
        }

        Customer customer = findbyid(id);
        if (customer == null) {
            throw new IllegalArgumentException("Customer not found!");
        }

        if (hasName) customer.setName(name.trim());
        if (hasLicenseNo) customer.setLicenseNo(licenseNo.trim());
        if (hasExpiry) customer.setLicenseExpiry(licenseExpiry);

        customerDAO.update(customer);
    }

   // check If License is expires finished or not
    public Customer validateCustomerForRental(int customerId, LocalDate rentalEndDate)
            throws SQLException, DriverLicenseInvalidException {
        Customer customer = findbyid(customerId);
        if (customer == null || !customer.isLicenseValid(rentalEndDate)) {
            throw new DriverLicenseInvalidException(
                "Customer not found or driver license expires before rental ends!"
            );
        }
        return customer;
    }
}
