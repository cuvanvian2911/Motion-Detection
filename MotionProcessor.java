package core;

import config.AppConfig;
import org.opencv.core.*;
import org.opencv.imgproc.Imgproc;
import java.util.ArrayList;
import java.util.List;
import org.opencv.imgcodecs.Imgcodecs;
import utils.DatabaseHelper;
import utils.SoundPlayer;
import utils.TelegramNotifier;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class MotionProcessor {
    // Khai báo Ma trận (Mat) ở mức Class để dùng lại.
    // Tránh việc khai báo mới 30 lần mỗi giây làm tràn bộ nhớ rác (Garbage Collector quá tải)
    private Mat previousFrame; // Lưu ảnh nền
    private Mat grayFrame;     // Lưu ảnh nền
    private Mat difference;    // Kết quả trừ 2 ma trận
    private Mat thresholdImg;  // Ảnh đã cắt ngưỡng
    private long firstFrameTime = 0;
    public boolean hasNewAlarm = false;

    // Biến thời gian dùng cho thuật toán Cooldown
    private long lastCaptureTime = 0;

    public MotionProcessor() {
        previousFrame = new Mat();
        grayFrame = new Mat();
        difference = new Mat();
        thresholdImg = new Mat();
    }

    // Hàm nhận vào ảnh thô và trả ra ảnh đã vẽ khung đỏ
    public Mat process(Mat frame) {
        // BƯỚC 1: TIỀN XỬ LÝ (PRE-PROCESSING)
        // Chuyển ảnh màu BGR sang ảnh Xám (Grayscale)
        Imgproc.cvtColor(frame, grayFrame, Imgproc.COLOR_BGR2GRAY);

        // Gaussian Blur: Làm mờ ảnh để khử nhiễu (noise)
        Imgproc.GaussianBlur(grayFrame, grayFrame, new Size(AppConfig.BLUR_SIZE, AppConfig.BLUR_SIZE), 0);

        if (firstFrameTime == 0) {
            firstFrameTime = System.currentTimeMillis(); // Bắt đầu bấm giờ lúc bật Cam
        }
        // Bỏ qua 3000ms (3 giây) đầu tiên chờ camera phần cứng ổn định độ sáng
        if (System.currentTimeMillis() - firstFrameTime < 3000) {
            grayFrame.copyTo(previousFrame); // Liên tục lấy nền mới nhất

            // In chữ màu Xanh báo hiệu cho người dùng biết là đang chờ
            Imgproc.putText(frame, "HE THONG DANG WARM-UP (CHONG NHIEU)..", new Point(10, 30),
                    Imgproc.FONT_HERSHEY_SIMPLEX, 1, new Scalar(0, 255, 0), 2);
            return frame; // Thoát vòng lặp, chưa cho phép báo động
        }

        // Khởi tạo: Nếu đây là khung hình đầu tiên, lưu ngay làm ảnh nền rồi bỏ qua
        if (previousFrame.empty()) {
            grayFrame.copyTo(previousFrame);
            return frame; // Trả ảnh gốc chưa xử lý về cho lần lặp đầu
        }

        // BƯỚC 2: TOÁN HỌC MẢNG (BACKGROUND SUBTRACTION)
        // Trị tuyệt đối hiệu của 2 ma trận: |Ảnh cũ - Ảnh mới|
        Core.absdiff(previousFrame, grayFrame, difference);

        // BƯỚC 3: PHÂN NGƯỠNG (THRESHOLDING)
        // Điểm ảnh nào khác biệt > 25 sẽ ép thành Trắng (255), còn lại ép về Đen (0)
        Imgproc.threshold(difference, thresholdImg, AppConfig.THRESHOLD_VALUE, 255, Imgproc.THRESH_BINARY);

        // Làm giãn nở để các khối trắng đứt gãy nối liền lại với nhau
        Imgproc.dilate(thresholdImg, thresholdImg, new Mat(), new Point(-1, -1), AppConfig.DILATE_ITERATIONS);

        // BƯỚC 4: TÌM ĐƯỜNG VIỀN (CONTOURS)
        List<MatOfPoint> contours = new ArrayList<>();
        Mat hierarchy = new Mat();
        Imgproc.findContours(thresholdImg, contours, hierarchy, Imgproc.RETR_EXTERNAL, Imgproc.CHAIN_APPROX_SIMPLE);

        boolean motionDetected = false;

        // Quét tất cả các viền bao quanh khối trắng

        for (MatOfPoint contour : contours) {
            // 2. Bỏ qua rác nhỏ (chỉ bắt vật thể có diện tích > 500)
            if (Imgproc.contourArea(contour) < 500) {
                continue;
            }

            motionDetected = true;

            // 3. Tự động vẽ các khung đỏ ôm sát khít vào từng vật thể di chuyển
            Rect rect = Imgproc.boundingRect(contour);
            Imgproc.rectangle(frame, new Point(rect.x, rect.y), new Point(rect.x + rect.width, rect.y + rect.height), new Scalar(0, 0, 255), 2);
        }

        // BƯỚC 5: LƯU DATABASE + COOLDOWN
        // Nếu có chuyển động thật sự, vẽ đúng 1 KHUNG BAO TRÙM LỚN NHẤT
        if (motionDetected) {
            Imgproc.putText(frame, "CANH BAO CHUYEN DONG!", new Point(10, 30), Imgproc.FONT_HERSHEY_SIMPLEX, 1, new Scalar(0, 0, 255), 2);
            long currentTime = System.currentTimeMillis();
            // COOLDOWN: Cứ 5 giây (5000ms) mới cho phép chụp 1 ảnh để chống đầy ổ cứng
            if (currentTime - lastCaptureTime > 5000) {
                lastCaptureTime = currentTime;
                // Format ngày giờ làm tên file
                LocalDateTime now = LocalDateTime.now();
                String timeString = now.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                String fileNameSafe = now.format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
                String imagePath = "CanhBao_" + fileNameSafe + ".jpg";
                // Lưu bức ảnh tĩnh .jpg ra đĩa cứng
                Imgcodecs.imwrite(imagePath, frame);
                // Đẩy lịch sử truy cập xuống CSDL MySQL
                DatabaseHelper.saveLog(timeString, imagePath);

                SoundPlayer.playAlarm();


                TelegramNotifier.sendAlertWithPhoto(imagePath);
                this.hasNewAlarm = true; // Phất cờ báo cho giao diện biết
            }
        }

        // Cập nhật lại khung hình nền cho lần lặp sát phía sau
        grayFrame.copyTo(previousFrame);

        return frame;
    }
}
