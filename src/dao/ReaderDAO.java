package dao;
import database.DBConnection;
import model.Reader;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReaderDAO {
    public void addReader( Reader r){
        String sql = "INSERT INTO readers(name, phone) VALUES (?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, r.getName());
            ps.setString(2, r.getPhone());
            ps.executeUpdate();
            System.out.println("✅ Đã thêm " + r.getName() + " vào DB!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public List<Reader> getAll() {
        List<Reader> list = new ArrayList<>();
        String sql = "SELECT * FROM readers";
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Reader(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("phone")

                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;

    }
    public void deleteReader(int id) {
        String sql = "DELETE FROM readers WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
            System.out.println("✅ Đã xóa ID " + id + " khỏi Database!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    public void updateReader(Reader r) {
        String sql = "UPDATE readers SET name = ?, phone = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, r.getName());
            ps.setString(2, r.getPhone());
            ps.setInt(3, r.getId());
            ps.executeUpdate();
            System.out.println("✅ Đã cập nhật ID " + r.getId() + " thành công!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
