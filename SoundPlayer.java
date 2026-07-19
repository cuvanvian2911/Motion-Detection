package utils;

import javax.sound.sampled.*;
import java.io.File;

public class SoundPlayer {
    public static void playAlarm() {
        // Chạy âm thanh trên một luồng nền riêng để không chặn vòng lặp Camera
        new Thread(() -> {
            try {
                File soundFile = new File("siren.wav"); // Đọc file âm thanh bạn vừa tải
                if (!soundFile.exists()) {
                    System.out.println("Báo lỗi: Không tìm thấy file siren.wav trong thư mục gốc!");
                    return;
                }
                AudioInputStream audioIn = AudioSystem.getAudioInputStream(soundFile);
                Clip clip = AudioSystem.getClip();
                clip.open(audioIn);

                // Bắt đầu phát tiếng hú
                clip.start();

                // Giữ luồng sống cho đến khi tiếng hú phát xong
                Thread.sleep(clip.getMicrosecondLength() / 1000);
            } catch (Exception e) {
                System.out.println("Lỗi phát âm thanh: " + e.getMessage());
            }
        }).start();
    }
}