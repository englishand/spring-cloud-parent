package org.example.video;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.embed.swing.SwingFXUtils;
import javafx.scene.Scene;
import javafx.scene.SnapshotParameters;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import javafx.stage.Stage;
import org.opencv.core.*;
import org.opencv.imgcodecs.Imgcodecs;
import org.opencv.imgproc.Imgproc;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;

/**
 * 方案概述
 * 1.使用JavaFX渲染高质量文字（支持复杂样式和字体）
 * 2.使用OpenCV处理图像帧（可选，用于特效）
 * 3.使用FFmpeg进行高效视频编码

 * 文字转视频处理类
 * 使用说明
 * 1.确保系统已安装FFmpeg并添加到PATH环境变量
 * 2.准备所需的字体文件（如NotoSansSC-Regular.ttf）
 * 3.根据需要修改配置参数（分辨率、帧率、持续时间等）
 * 4.通过addTextContent()方法添加要显示的文字内容
 */
public class TextToVideoGenerator extends Application {
    //参数配置
    private static final int Width = 1280;
    private static final int Height = 720;
    private static final int Fps = 24;
    private static final int Duration_Seconds = 5;
    private static final String Output_Video = "D://output.mp4";
    private static final String Temp_Frame_Dir = "frames";
    private static final String Font_File = "NotoSans-Regular.ttf";//todo 需要替换字体文件

    private final List<TextContent> textContents = new ArrayList<TextContent>();

    public static void main(String[] args) {
        System.out.println("OpenCV版本: " + Core.VERSION);
        //初始化OpenCv
        System.loadLibrary(Core.NATIVE_LIBRARY_NAME);
        //添加文本内容
        TextToVideoGenerator generator = new TextToVideoGenerator();
        generator.addTextContent("欢迎观看",2,4,72,Color.WHITE);
        generator.addTextContent("专业文字转视频演示", 4, 8, 60, Color.YELLOW);
        //启用Javafx应用
        launch(args);
    }

    public void addTextContent(String text, double startTime, double endTime, double fontSize, Color color) {
        textContents.add(new TextContent(text,startTime,endTime,fontSize,color));
    }


    @Override
    public void start(Stage primaryStage) throws InterruptedException {
        // 不显示实际窗口
        primaryStage.setWidth(1);
        primaryStage.setHeight(1);
        primaryStage.show();
        new Thread(() -> {
            try {
                // 1. 创建临时帧目录
                Path tempDir = Paths.get(Temp_Frame_Dir);
                if (!Files.exists(tempDir)) {
                    Files.createDirectories(tempDir);
                }

                // 2. 生成所有帧
                generateFrames();

                // 3. 使用FFmpeg合成视频
                assembleVideoWithFFmpeg();

                // 4. 清理临时文件
                cleanupTempFiles();

                System.out.println("视频生成完成: " + Output_Video);
                Platform.exit();
            } catch (Exception e) {
                e.printStackTrace();
                Platform.exit();
            }
        }).start();
//        try {
//            //1.创建临时帧目录
//            Path tempDir = Paths.get(Temp_Frame_Dir);
//            if (!Files.exists(tempDir)){
//                Files.createDirectory(tempDir);
//            }
//            //2.生成所有帧
//            generateFrames();
//
//            // 3. 使用FFmpeg合成视频
//            assembleVideoWithFFmpeg();
//
//            // 4. 清理临时文件
//            cleanupTempFiles();
//
//            System.out.println("视频生成完成: " + Output_Video);
//            Platform.exit();
//        }catch (Exception e){
//            e.printStackTrace();
//            Platform.exit();
//        }
    }

    private void generateFrames() throws IOException, InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        Platform.runLater(() -> {
            try {
                //设置javafx场景用于渲染
                Text textNode = new Text();
                textNode.setTextAlignment(TextAlignment.CENTER);

                StackPane root = new StackPane(textNode);
                root.setStyle("-fx-background-color: #000000");

                Scene scene = new Scene(root, Width, Height);
                //为每一帧生成图像
                for (int frame = 0; frame < Fps*Duration_Seconds; frame++) {
                    double currentTime = (double) frame /Fps;
                    //清除之前的文本
                    textNode.setText("");
                    // 添加当前时间应该显示的所有文本
                    for (TextContent content : textContents) {
                        if (currentTime >= content.startTime && currentTime <= content.endTime) {
                            // 计算动画效果（例如淡入淡出）
                            double progress = (currentTime - content.startTime) / (content.endTime - content.startTime);
                            double opacity = calculateOpacity(progress);
                            Color animatedColor = content.color.deriveColor(0, 1, 1, opacity);

                            // 设置文本属性
                            textNode.setText(textNode.getText() + (textNode.getText().isEmpty() ? "" : "\n") + content.text);
                            textNode.setFont(Font.loadFont(getClass().getResourceAsStream(Font_File), content.fontSize));
                            textNode.setFill(animatedColor);
                        }
                    }
                    // 如果当前帧有文本，则截图保存
                    if (!textNode.getText().isEmpty()) {
                        WritableImage image = root.snapshot(new SnapshotParameters(), null);
                        BufferedImage bufferedImage = SwingFXUtils.fromFXImage(image, null);

                        // 可选：使用OpenCV处理图像
                        bufferedImage = applyOpenCVEffects(bufferedImage, frame);

                        // 保存帧
                        File outputFile = new File(Temp_Frame_Dir + "/frame_" + String.format("%05d", frame) + ".png");
                        ImageIO.write(bufferedImage, "png", outputFile);
                    }
                }
                latch.countDown();
            } catch (IOException e) {
                e.printStackTrace();
                latch.countDown();
            }
        });
        latch.await();
    }
    private BufferedImage applyOpenCVEffects(BufferedImage inputImage, int frameIndex) {
        try {
            // 转换为OpenCV Mat格式
            Mat mat = new Mat();
            byte[] pixels = ((java.awt.image.DataBufferByte) inputImage.getRaster().getDataBuffer()).getData();
            mat.put(0, 0, pixels);

            // 示例效果：随时间变化的模糊效果
            if (frameIndex % 30 == 0) {
                Imgproc.GaussianBlur(mat, mat, new org.opencv.core.Size(5, 5), 0);
            }

            // 转换回BufferedImage
            MatOfByte mob = new MatOfByte();
            Imgcodecs.imencode(".png", mat, mob);
            byte[] byteArray = mob.toArray();
            return ImageIO.read(new java.io.ByteArrayInputStream(byteArray));
        } catch (Exception e) {
            e.printStackTrace();
            return inputImage;
        }
    }

    private double calculateOpacity(double progress) {
        // 淡入淡出效果
        if (progress < 0.2) return progress * 5; // 快速淡入
        if (progress > 0.8) return 1 - (progress - 0.8) * 5; // 快速淡出
        return 1.0;
    }

    private void assembleVideoWithFFmpeg() throws IOException, InterruptedException {
        // 使用FFmpeg CLI工具合成视频
        ProcessBuilder pb = new ProcessBuilder(
                "ffmpeg",
                "-y", // 覆盖输出文件
                "-framerate", String.valueOf(Fps),
                "-i", Temp_Frame_Dir + "/frame_%05d.png",
                "-c:v", "libx264",
                "-preset", "slow",
                "-crf", "18",
                "-pix_fmt", "yuv420p",
                "-vf", "scale=" + Width + ":" + Height + ":flags=lanczos",
                "-r", String.valueOf(Fps),
                Output_Video
        );

        Process process = pb.start();
        int exitCode = process.waitFor();

        if (exitCode != 0) {
            throw new IOException("FFmpeg process exited with code " + exitCode);
        }
    }

    private void cleanupTempFiles() throws IOException {
        Files.walk(Paths.get(Temp_Frame_Dir))
                .filter(Files::isRegularFile)
                .forEach(path -> {
                    try {
                        Files.delete(path);
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                });
        Files.deleteIfExists(Paths.get(Temp_Frame_Dir));
    }
}
