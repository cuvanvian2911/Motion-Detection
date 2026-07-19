package core;

import org.opencv.core.Mat;
import org.opencv.videoio.VideoCapture;
import org.opencv.videoio.Videoio; // Nhớ có dòng import mới này

public class CameraManager {
    // Đối tượng VideoCapture để giao tiếp với phần cứng camera
    private VideoCapture camera;

    // Khởi tạo: Mở camera dựa trên ID (0 là webcam mặc định của máy)
    public CameraManager(int cameraId) {
        this.camera = new VideoCapture(cameraId);

        // ÉP PHẦN CỨNG CAMERA LÊN CHUẨN HD (1280x720) CHO HÌNH ẢNH TO VÀ NÉT
        this.camera.set(Videoio.CAP_PROP_FRAME_WIDTH, 1280);
        this.camera.set(Videoio.CAP_PROP_FRAME_HEIGHT, 720);
        this.camera.set(Videoio.CAP_PROP_FPS, 60);
    }

    // Kiểm tra xem phần cứng camera đã mở thành công chưa
    public boolean isOpened() { return camera.isOpened(); }

    // Đọc một khung hình (frame) từ camera. Trả về true nếu thành công.
    public boolean readFrame(Mat frame) {
        return camera.read(frame);
    }

    // Giải phóng bộ nhớ và tắt đèn camera.
    // Rất quan trọng để không bị rò rỉ RAM hoặc treo thiết bị.
    public void release() { camera.release(); }
}