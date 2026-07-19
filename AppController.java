package controller;

import core.CameraManager;
import core.MotionProcessor;
import javafx.animation.FadeTransition;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.util.Duration;
import org.opencv.core.Mat;
import org.opencv.core.MatOfByte;
import org.opencv.imgcodecs.Imgcodecs;

import java.io.ByteArrayInputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javafx.animation.ScaleTransition;

public class AppController {
    @FXML private BorderPane mainPane;
    @FXML private ImageView cameraView;
    @FXML private Button toggleButton;
    @FXML private Label statusLabel;
    @FXML private Label countLabel;
    @FXML private ListView<String> logListView;

    private CameraManager cameraManager;
    private MotionProcessor motionProcessor;
    private boolean isCameraActive = false;
    private int alarmCount = 0;

    @FXML
    public void initialize() {
        toggleButton.setOnMouseEntered(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(150), toggleButton);
            st.setToX(1.05); // To ra 5%
            st.setToY(1.05);
            st.play();
        });
        toggleButton.setOnMouseExited(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(150), toggleButton);
            st.setToX(1.0); // Trở về kích thước gốc
            st.setToY(1.0);
            st.play();
        });
    }
    @FXML
    protected void onToggleCamera() {
        if (!isCameraActive) {
            cameraManager = new CameraManager(0);
            motionProcessor = new MotionProcessor();

            if (cameraManager.isOpened()) {
                isCameraActive = true;
                toggleButton.setText("TẮT HỆ THỐNG");
                toggleButton.getStyleClass().remove("btn-start");
                toggleButton.getStyleClass().add("btn-stop");

                statusLabel.setText("Trạng thái: ĐANG TUẦN TRA");
                statusLabel.setStyle("-fx-text-fill: #10ac84;");

                Thread cameraThread = new Thread(this::runCameraLoop);
                cameraThread.setDaemon(true);
                cameraThread.start();
            }
        } else {
            isCameraActive = false;
            toggleButton.setText("KHỞI ĐỘNG HỆ THỐNG");
            toggleButton.getStyleClass().remove("btn-stop");
            toggleButton.getStyleClass().add("btn-start");

            statusLabel.setText("Trạng thái: ĐÃ TẮT");
            statusLabel.setStyle("-fx-text-fill: #8395a7;");

            cameraManager.release();
            cameraView.setImage(null);
        }
    }

    private void runCameraLoop() {
        Mat frame = new Mat();
        while (isCameraActive && cameraManager.readFrame(frame)) {
            Mat processedFrame = motionProcessor.process(frame);
            Image imageToShow = mat2Image(processedFrame);

            Platform.runLater(() -> {
                cameraView.setImage(imageToShow);

                // KIỂM TRA: Nếu MotionProcessor vừa bắt được trộm -> Chớp màn hình
                if (motionProcessor.hasNewAlarm) {
                    motionProcessor.hasNewAlarm = false; // Tắt cờ đi để chờ lượt sau
                    triggerDashboardAlarm();
                }
            });
        }
    }

    private void triggerDashboardAlarm() {
        // Cập nhật đếm số lần
        alarmCount++;
        countLabel.setText("Tổng số báo động: " + alarmCount);

        // Chèn thêm 1 dòng vào Bảng danh sách bên phải
        String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        logListView.getItems().add(0, "[ " + time + " ]  PHÁT HIỆN XÂM NHẬP!");

        // HIỆU ỨNG NHẤP NHÁY ĐÈN ĐỎ CẢNH BÁO
        mainPane.getStyleClass().add("alarm-pulse");
        FadeTransition ft = new FadeTransition(Duration.millis(250), mainPane);
        ft.setFromValue(1.0);
        ft.setToValue(0.2);
        ft.setCycleCount(6); // Chớp 3 lần liên tục
        ft.setAutoReverse(true);
        ft.setOnFinished(e -> mainPane.getStyleClass().remove("alarm-pulse"));
        ft.play();
    }

    private Image mat2Image(Mat frame) {
        MatOfByte buffer = new MatOfByte();
        Imgcodecs.imencode(".png", frame, buffer);
        return new Image(new ByteArrayInputStream(buffer.toArray()));
    }
}