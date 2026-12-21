package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import model.Customer;

public class CustomerDAO {

    private static final String SELECT =
        "SELECT customer_id, name, license_no, license_expiry FROM customers";

    public void insert(Customer cu) throws SQLException {
        String sql = "INSERT INTO customers (name, license_no, license_expiry) VALUES (?,?,?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, new String[] {"customer_id"})) {
            ps.setString(1, cu.getName());
            ps.setString(2, cu.getLicenseNo());
            ps.setObject(3, cu.getLicenseExpiry());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) cu.setCustomerId(keys.getInt(1));
            }
        }
    }

    public Customer findById(int id) throws SQLException {
        String sql = SELECT + " WHERE customer_id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public Customer findByLicenseNo(String licenseNo) throws SQLException {
        String sql = SELECT + " WHERE license_no = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, licenseNo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public List<Customer> findAll() throws SQLException {
        List<Customer> list = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(SELECT + " ORDER BY customer_id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    public boolean update(Customer cu) throws SQLException {
        String sql = "UPDATE customers SET name=?, license_no=?, license_expiry=? WHERE customer_id=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, cu.getName());
            ps.setString(2, cu.getLicenseNo());
            ps.setObject(3, cu.getLicenseExpiry());
            ps.setInt(4, cu.getCustomerId());
            return ps.executeUpdate() > 0;
        }
    }

    private Customer mapRow(ResultSet rs) throws SQLException {
        return new Customer(
            rs.getInt("customer_id"),
            rs.getString("name"),
            rs.getString("license_no"),
            rs.getObject("license_expiry", LocalDate.class));
    }
}
