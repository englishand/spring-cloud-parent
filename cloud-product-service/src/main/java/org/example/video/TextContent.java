package org.example.video;

import javafx.scene.paint.Color;

public class TextContent {
    String text;
    double startTime;
    double endTime;
    double fontSize;
    Color color;

    public TextContent(String text, double startTime, double endTime, double fontSize, Color color) {
        this.text = text;
        this.startTime = startTime;
        this.endTime = endTime;
        this.fontSize = fontSize;
        this.color = color;
    }
}
