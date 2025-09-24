package org.example.factory.normal;

import org.example.factory.normal.impl.Circle;

public class CircleFactory implements ShapeFactory{
    @Override
    public Shape createShape() {
        return new Circle();
    }
}
