package utils;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.file.Files;

public class TelegramNotifier {
    private static final String BOT_TOKEN = "8888797406:AAHcPtDjMkV5x9IXFWP2IMlCPvCZuuodS9Q";
    private static final String CHAT_ID = "8138318768";

    public static void sendAlertWithPhoto(String imagePath) {
        new Thread(() -> {
            try {
                File file = new File(imagePath);
                String boundary = "===" + System.currentTimeMillis() + "===";
                URL url = new URL("https://api.telegram.org/bot" + BOT_TOKEN + "/sendPhoto?chat_id=" + CHAT_ID);

                // Khởi tạo luồng kết nối Internet
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setDoOutput(true);
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "multipart/form-data; boundary=" + boundary);

                try (OutputStream outputStream = conn.getOutputStream();
                     PrintWriter writer = new PrintWriter(new OutputStreamWriter(outputStream, "UTF-8"), true)) {

                    // Đóng gói bức ảnh
                    writer.append("--").append(boundary).append("\r\n");
                    writer.append("Content-Disposition: form-data; name=\"photo\"; filename=\"").append(file.getName()).append("\"\r\n");
                    writer.append("Content-Type: image/jpeg\r\n\r\n").flush();

                    // Truyền byte dữ liệu ảnh qua mạng
                    Files.copy(file.toPath(), outputStream);
                    outputStream.flush();

                    writer.append("\r\n").flush();
                    writer.append("--").append(boundary).append("--\r\n").flush();
                }

                // Đợi máy chủ Telegram xác nhận
                if (conn.getResponseCode() == 200) {
                    System.out.println("Đã gửi ảnh cảnh báo qua Telegram thành công!");
                } else {
                    System.out.println("Lỗi gửi Telegram (Mã lỗi): " + conn.getResponseCode());
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }
}