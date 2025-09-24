package org.example.factory.normal.impl;

import org.example.factory.normal.Shape;

public class Circle implements Shape {
    @Override
    public void draw() {
        System.out.println("Inside Circle::draw() method.");
    }
}
