package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import model.SUV;
import model.Sedan;
import model.Vehicle;

public class VehicleDAO {

    private static final String SELECT =
        "SELECT vehicle_id, branch_id, plate_number, vehicle_type, daily_rate, state, " +
        "trunk_size, seats, is_4wd FROM fleet_vehicles";

    public void insert(Vehicle v) throws SQLException {
        String sql = "INSERT INTO fleet_vehicles (vehicle_id, branch_id, plate_number, vehicle_type, " +
                     "daily_rate, state, trunk_size, seats, is_4wd) VALUES (?,?,?,?,?,?,?,?,?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, v.getVehicleId());
            bindFields(ps, v, 2);
            ps.executeUpdate();
        }
    }

    public Vehicle findById(String id) throws SQLException {
        String sql = SELECT + " WHERE vehicle_id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public List<Vehicle> findAll() throws SQLException {
        return query(SELECT + " ORDER BY vehicle_id", null, null);
    }

    public List<Vehicle> findByBranch(int branchId) throws SQLException {
        return query(SELECT + " WHERE branch_id = ? ORDER BY vehicle_id", branchId, null);
    }

    public List<Vehicle> findByState(String state) throws SQLException {
        return query(SELECT + " WHERE state = ? ORDER BY vehicle_id", null, state);
    }

    public boolean update(Vehicle v) throws SQLException {
        String sql = "UPDATE fleet_vehicles SET branch_id=?, plate_number=?, vehicle_type=?, daily_rate=?, " +
                     "state=?, trunk_size=?, seats=?, is_4wd=? WHERE vehicle_id=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            bindFields(ps, v, 1);
            ps.setString(9, v.getVehicleId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateState(String id, String newState) throws SQLException {
        String sql = "UPDATE fleet_vehicles SET state = ? WHERE vehicle_id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, newState);
            ps.setString(2, id);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Atomically updates vehicle state only if current DB state matches expectedState.
     */
    public boolean updateStateIfCurrent(String id, String expectedState, String newState)
            throws SQLException {
        String sql = "UPDATE fleet_vehicles SET state = ? WHERE vehicle_id = ? AND state = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, newState);
            ps.setString(2, id);
            ps.setString(3, expectedState);
            return ps.executeUpdate() == 1;
        }
    }

    private List<Vehicle> query(String sql, Integer intParam, String strParam) throws SQLException {
        List<Vehicle> list = new ArrayList<>();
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

    private void bindFields(PreparedStatement ps, Vehicle v, int i) throws SQLException {
        ps.setInt(i, v.getBranchId());
        ps.setString(i + 1, v.getPlateNumber());
        ps.setString(i + 2, v instanceof SUV ? "SUV" : "SEDAN");
        ps.setDouble(i + 3, v.getDailyRate());
        ps.setString(i + 4, v.getState());

        if (v instanceof Sedan) {
            ps.setInt(i + 5, ((Sedan) v).getTrunkSize());
            ps.setNull(i + 6, Types.INTEGER);
            ps.setNull(i + 7, Types.BOOLEAN);
        } else if (v instanceof SUV) {
            ps.setNull(i + 5, Types.INTEGER);
            ps.setInt(i + 6, ((SUV) v).getSeats());
            ps.setBoolean(i + 7, ((SUV) v).is4wd());
        } else {
            ps.setNull(i + 5, Types.INTEGER);
            ps.setNull(i + 6, Types.INTEGER);
            ps.setNull(i + 7, Types.BOOLEAN);
        }
    }

    private Vehicle mapRow(ResultSet rs) throws SQLException {
        String vehicleId = rs.getString("vehicle_id");
        String plateNumber = rs.getString("plate_number");
        int branchId = rs.getInt("branch_id");
        double dailyRate = rs.getDouble("daily_rate");
        String state = rs.getString("state");

        if ("SUV".equalsIgnoreCase(rs.getString("vehicle_type"))) {
            return new SUV(
                vehicleId, plateNumber, branchId, dailyRate, state,
                rs.getInt("seats"), rs.getBoolean("is_4wd")
            );
        } else {
            return new Sedan(
                vehicleId, plateNumber, branchId, dailyRate, state,
                rs.getInt("trunk_size")
            );
        }
    }
}
