package main;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.opencv.core.Core;

public class MainFX extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        // Nạp file giao diện XML
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("layout.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 1200, 800);

        stage.setTitle("Security Camera - JavaFX Edition");
        stage.setScene(scene);
        stage.setMaximized(true); // Tự động bung toàn màn hình
        stage.show();
    }

    public static void main(String[] args) {
        // Khởi động lõi OpenCV đầu tiên
        System.loadLibrary(Core.NATIVE_LIBRARY_NAME);
        // Chạy giao diện JavaFX
        launch(args);
    }
}