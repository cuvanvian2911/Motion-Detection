package utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class DatabaseHelper {
    // 1. Cấu hình kết nối JDBC
    // Chỉ định loại CSDL là MySQL, địa chỉ localhost, cổng 3306 và Database tên CameraSecurity
    private static final String URL = "jdbc:mysql://localhost:3306/CameraSecurity";
    private static final String USER = "root";
    private static final String PASSWORD = "123456";

    // 2. Hàm đẩy dữ liệu cảnh báo xuống MySQL
    public static void saveLog(String detectedTime, String imagePath) {
        // Dùng dấu '?' để chống lỗi bảo mật SQL Injection
        String sql = "INSERT INTO MotionLogs (detected_time, image_path) VALUES (?, ?)";

        // Dùng cú pháp 'try-with-resources' để Java tự động đóng Kết nối sau khi chạy xong
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            // Gắn dữ liệu thật vào vị trí 2 dấu '?'
            pstmt.setString(1, detectedTime); // Đẩy thời gian vào dấu ? thứ nhất
            pstmt.setString(2, imagePath);    // Đẩy đường dẫn ảnh vào dấu ? thứ hai

            // Thực thi lệnh INSERT
            pstmt.executeUpdate();
            System.out.println("Đã lưu cảnh báo vào Database: " + detectedTime);

        } catch (SQLException e) {
            System.out.println("Lỗi lưu Database: " + e.getMessage());
        }
    }
}