package database;

import java.sql.Connection;
import java.sql.DriverManager;

public class DBConnection {
    public static Connection getConnection() {
        Connection conn = null;
        try {
            // 1. Thông tin kết nối
            String url = "jdbc:mysql://localhost:3306/library";
            String user = "root";
            String password = "123456";

            // 2. Thực hiện kết nối
            conn = DriverManager.getConnection(url, user, password);
        } catch (Exception e) {
            System.out.println("Lỗi kết nối: " + e.getMessage());
        }
        return conn;
    }
}