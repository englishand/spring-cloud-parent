package org.example.factory.normal;

import org.example.factory.normal.impl.Rectangle;

public class RectangleFactory implements ShapeFactory{
    @Override
    public Shape createShape() {
        return new Rectangle();
    }
}
