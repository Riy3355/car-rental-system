package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import model.Rental;

public class RentalDAO {

    private static final String SELECT =
        "SELECT rental_id, vehicle_id, customer_id, start_date, end_date, total_cost, rental_status " +
        "FROM customer_rentals";

    public void insert(Rental r) throws SQLException {
        String status = (r.getRentalStatus() == null || r.getRentalStatus().isEmpty())
                ? "ACTIVE" : r.getRentalStatus();
        String sql = "INSERT INTO customer_rentals (vehicle_id, customer_id, start_date, end_date, total_cost, rental_status) " +
                     "VALUES (?,?,?,?,?,?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, new String[] {"rental_id"})) {
            ps.setString(1, r.getVehicleId());
            ps.setInt(2, r.getCustomerId());
            ps.setObject(3, r.getStartDate());
            ps.setObject(4, r.getEndDate());
            ps.setDouble(5, r.getTotalCost());
            ps.setString(6, status);
            ps.executeUpdate();
            r.setRentalStatus(status);
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) r.setRentalId(keys.getInt(1));
            }
        }
    }

    /**
     * Atomic JDBC transaction (with rollback on failure):
     * Transitions vehicle state from HELD to RENTED and inserts the rental record together.
     */
    public boolean confirmRentalTransaction(Rental r) throws SQLException {
        String status = (r.getRentalStatus() == null || r.getRentalStatus().isEmpty())
                ? "ACTIVE" : r.getRentalStatus();
        String updateCarSql = "UPDATE fleet_vehicles SET state = 'RENTED' WHERE vehicle_id = ? AND state = 'HELD'";
        String insertRentalSql =
            "INSERT INTO customer_rentals (vehicle_id, customer_id, start_date, end_date, total_cost, rental_status) " +
            "VALUES (?,?,?,?,?,?)";

        try (Connection c = DBConnection.getConnection()) {
            c.setAutoCommit(false);
            try (PreparedStatement psCar = c.prepareStatement(updateCarSql);
                 PreparedStatement psRental = c.prepareStatement(insertRentalSql, new String[] {"rental_id"})) {

                psCar.setString(1, r.getVehicleId());
                if (psCar.executeUpdate() != 1) {
                    c.rollback();
                    return false;
                }

                psRental.setString(1, r.getVehicleId());
                psRental.setInt(2, r.getCustomerId());
                psRental.setObject(3, r.getStartDate());
                psRental.setObject(4, r.getEndDate());
                psRental.setDouble(5, r.getTotalCost());
                psRental.setString(6, status);
                psRental.executeUpdate();
                r.setRentalStatus(status);

                try (ResultSet keys = psRental.getGeneratedKeys()) {
                    if (keys.next()) r.setRentalId(keys.getInt(1));
                }

                c.commit();
                return true;
            } catch (SQLException ex) {
                c.rollback();
                throw ex;
            }
        }
    }

    /**
     * Atomic JDBC transaction for returning a rented vehicle:
     * Marks the active rental as COMPLETED and moves the vehicle from RENTED to MAINTENANCE.
     */
    public boolean returnVehicleTransaction(String vehicleId) throws SQLException {
        String updateCarSql =
            "UPDATE fleet_vehicles SET state = 'MAINTENANCE' WHERE vehicle_id = ? AND state = 'RENTED'";
        String completeRentalSql =
            "UPDATE customer_rentals SET rental_status = 'COMPLETED' WHERE vehicle_id = ? AND rental_status = 'ACTIVE'";

        try (Connection c = DBConnection.getConnection()) {
            c.setAutoCommit(false);
            try (PreparedStatement psCar = c.prepareStatement(updateCarSql);
                 PreparedStatement psRental = c.prepareStatement(completeRentalSql)) {

                psCar.setString(1, vehicleId);
                if (psCar.executeUpdate() != 1) {
                    c.rollback();
                    return false;
                }

                psRental.setString(1, vehicleId);
                psRental.executeUpdate();

                c.commit();
                return true;
            } catch (SQLException ex) {
                c.rollback();
                throw ex;
            }
        }
    }

    public Rental findById(int id) throws SQLException {
        String sql = SELECT + " WHERE rental_id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public List<Rental> findAll() throws SQLException {
        List<Rental> list = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(SELECT + " ORDER BY rental_id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    public List<Rental> findByCustomer(int customerId) throws SQLException {
        return findBy("customer_id = ?", customerId, null);
    }

    public List<Rental> findByVehicle(String vehicleId) throws SQLException {
        return findBy("vehicle_id = ?", null, vehicleId);
    }

    public boolean update(Rental r) throws SQLException {
        String sql = "UPDATE customer_rentals SET vehicle_id=?, customer_id=?, start_date=?, " +
                     "end_date=?, total_cost=?, rental_status=? WHERE rental_id=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, r.getVehicleId());
            ps.setInt(2, r.getCustomerId());
            ps.setObject(3, r.getStartDate());
            ps.setObject(4, r.getEndDate());
            ps.setDouble(5, r.getTotalCost());
            ps.setString(6, r.getRentalStatus());
            ps.setInt(7, r.getRentalId());
            return ps.executeUpdate() > 0;
        }
    }

    private List<Rental> findBy(String where, Integer intParam, String strParam) throws SQLException {
        List<Rental> list = new ArrayList<>();
        String sql = SELECT + " WHERE " + where + " ORDER BY rental_id";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (intParam != null) ps.setInt(1, intParam);
            if (strParam != null) ps.setString(1, strParam);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    private Rental mapRow(ResultSet rs) throws SQLException {
        return new Rental(
            rs.getInt("rental_id"),
            rs.getString("vehicle_id"),
            rs.getInt("customer_id"),
            rs.getObject("start_date", LocalDate.class),
            rs.getObject("end_date", LocalDate.class),
            rs.getDouble("total_cost"),
            rs.getString("rental_status")
        );
    }
}
