package org.example.factory.normal;

public class Test {

    public static void main(String[] args) {
        ShapeFactory shapeFactory = new CircleFactory();
        Shape circle = shapeFactory.createShape();
        circle.draw();

        shapeFactory = new RectangleFactory();
        Shape rectangle = shapeFactory.createShape();
        rectangle.draw();
    }
}
