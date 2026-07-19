package config;

public class AppConfig {
    // Kích thước của ma trận chập (Kernel) dùng để làm mờ ảnh.
    // Số 21 nghĩa là ma trận 21x21. Phải là số lẻ để có tâm đối xứng.
    // Tác dụng: Giúp loại bỏ nhiễu hạt (noise) của camera, tránh báo động giả do camera rung hoặc nhiễu sáng.
    public static final int BLUR_SIZE = 21;

    // Ngưỡng sai lệch màu sắc (từ 0 đến 255).
    // Tác dụng: Nếu sự khác biệt giữa khung hình cũ và mới lớn hơn 25, đánh dấu đó là vùng có chuyển động (màu trắng)
    public static final int THRESHOLD_VALUE = 40;

    // Số lần lặp lại thuật toán giãn nở (Dilate).
    // Tác dụng: Các vùng chuyển động thường bị đứt gãy thành nhiều vệt. Lệnh giãn nở giúp nối các vệt nhỏ thành một khối.
    public static final int DILATE_ITERATIONS = 3;

    // Diện tích tối thiểu của một vật thể chuyển động (tính bằng pixel).
    // Tác dụng: Lọc bỏ các chuyển động quá nhỏ (như con muỗi bay qua, lá cây rung).//
    public static final int MIN_CONTOUR_AREA = 15000;
}
