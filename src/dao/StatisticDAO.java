package dao;

import database.DBConnection;
import model.BookStatistic;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StatisticDAO {

    // UC2: Thống kê sách mượn nhiều nhất
    public List<BookStatistic> getTopBorrowedBooks() {
        List<BookStatistic> list = new ArrayList<>();
        String sql = "SELECT b.title, COUNT(br.id) as total " +
                "FROM books b " +
                "LEFT JOIN borrow br ON b.id = br.book_id " +
                "GROUP BY b.id " +
                "ORDER BY total DESC";

        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                list.add(new BookStatistic(
                        rs.getString("title"),
                        rs.getInt("total")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // UC3 (Phần 1): Thống kê tổng số lượng kho sách
    public List<String> getInventoryStatus() {
        List<String> status = new ArrayList<>();
        String sqlTotal = "SELECT SUM(quantity) FROM books";
        String sqlBorrowed = "SELECT COUNT(*) FROM borrow WHERE status = 'Đang mượn'";

        try (Connection conn = DBConnection.getConnection()) {
            Statement st1 = conn.createStatement();
            ResultSet rs1 = st1.executeQuery(sqlTotal);
            if (rs1.next()) {
                status.add("📚 Tổng số đầu sách có trong kho: " + rs1.getInt(1));
            }

            Statement st2 = conn.createStatement();
            ResultSet rs2 = st2.executeQuery(sqlBorrowed);
            if (rs2.next()) {
                status.add("📖 Số lượt sách đang được mượn: " + rs2.getInt(1));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return status;
    }

    // UC3 (Phần 2): Danh sách sách đang mượn và kiểm tra quá hạn
    public List<model.BorrowedBook> getOverdueBooks() {
        List<model.BorrowedBook> list = new ArrayList<>();
        // Đã gộp và sửa logic DATE_FORMAT để hiển thị ngày dd/MM/yyyy
        String sql = "SELECT r.name, b.title, " +
                "DATE_FORMAT(br.return_date, '%d/%m/%Y') as han_tra, " +
                "CASE WHEN br.return_date < CURDATE() THEN 'QUÁ HẠN' ELSE 'Đang mượn' END as tinh_trang " +
                "FROM borrow br " +
                "JOIN readers r ON br.reader_id = r.id " +
                "JOIN books b ON br.book_id = b.id " +
                "WHERE br.status = 'Đang mượn'";

        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new model.BorrowedBook(
                        rs.getString("name"),
                        rs.getString("title"),
                        rs.getString("han_tra"),
                        rs.getString("tinh_trang")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }
}