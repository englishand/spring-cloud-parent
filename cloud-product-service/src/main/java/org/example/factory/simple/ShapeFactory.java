package org.example.factory.simple;

import org.example.factory.simple.impl.Circle;
import org.example.factory.simple.impl.Rectangle;

public class ShapeFactory {

    public Shape getShape(String shapeName) {
        switch (shapeName) {
            case "Circle":
                return new Circle();
            case "Rectangle":
                return new Rectangle();

        }
        return null;
    }

    public static void main(String[] args) {
        ShapeFactory shapeFactory = new ShapeFactory();
        Shape shape = shapeFactory.getShape("Circle");
        shape.draw();

        Shape shape2 = shapeFactory.getShape("Rectangle");
        shape2.draw();
    }
}
