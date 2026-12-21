package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import model.InspectionRecord;

public class InspectionDAO {

    private static final String SELECT =
        "SELECT inspection_id, vehicle_id, inspection_date, notes, passed FROM inspection_records";

    public void insert(InspectionRecord i) throws SQLException {
        String sql = "INSERT INTO inspection_records (vehicle_id, inspection_date, notes, passed) VALUES (?,?,?,?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, new String[] {"inspection_id"})) {
            ps.setString(1, i.getVehicleId());
            ps.setObject(2, i.getInspectionDate());
            ps.setString(3, i.getNotes());
            ps.setBoolean(4, i.isPassed());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) i.setRecordId(keys.getInt(1));
            }
        }
    }

    public InspectionRecord findById(int id) throws SQLException {
        String sql = SELECT + " WHERE inspection_id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public List<InspectionRecord> findAll() throws SQLException {
        List<InspectionRecord> list = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(SELECT + " ORDER BY inspection_id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    public List<InspectionRecord> findByVehicle(String vehicleId) throws SQLException {
        List<InspectionRecord> list = new ArrayList<>();
        String sql = SELECT + " WHERE vehicle_id = ? ORDER BY inspection_date DESC";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, vehicleId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    public boolean update(InspectionRecord i) throws SQLException {
        String sql = "UPDATE inspection_records SET vehicle_id=?, inspection_date=?, notes=?, passed=? " +
                     "WHERE inspection_id=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, i.getVehicleId());
            ps.setObject(2, i.getInspectionDate());
            ps.setString(3, i.getNotes());
            ps.setBoolean(4, i.isPassed());
            ps.setInt(5, i.getRecordId());
            return ps.executeUpdate() > 0;
        }
    }

    private InspectionRecord mapRow(ResultSet rs) throws SQLException {
        return new InspectionRecord(
            rs.getInt("inspection_id"),
            rs.getString("vehicle_id"),
            rs.getObject("inspection_date", LocalDate.class),
            rs.getString("notes"),
            rs.getBoolean("passed")
        );
    }
}
