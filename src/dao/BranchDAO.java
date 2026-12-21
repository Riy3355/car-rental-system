package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.Branch;

public class BranchDAO {

    private static final String SELECT = "SELECT branch_id, name, city FROM branch_locations";

    public void insert(Branch b) throws SQLException {
        String sql = "INSERT INTO branch_locations (name, city) VALUES (?,?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, new String[] {"branch_id"})) {
            ps.setString(1, b.getName());
            ps.setString(2, b.getCity());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) b.setBranchId(keys.getInt(1));
            }
        }
    }

    public Branch findById(int id) throws SQLException {
        String sql = SELECT + " WHERE branch_id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public List<Branch> findAll() throws SQLException {
        List<Branch> list = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(SELECT + " ORDER BY branch_id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    public boolean update(Branch b) throws SQLException {
        String sql = "UPDATE branch_locations SET name=?, city=? WHERE branch_id=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, b.getName());
            ps.setString(2, b.getCity());
            ps.setInt(3, b.getBranchId());
            return ps.executeUpdate() > 0;
        }
    }

    private Branch mapRow(ResultSet rs) throws SQLException {
        return new Branch(rs.getInt("branch_id"), rs.getString("name"), rs.getString("city"));
    }
}
