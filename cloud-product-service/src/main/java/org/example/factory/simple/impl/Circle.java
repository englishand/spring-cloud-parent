package org.example.factory.simple.impl;

import org.example.factory.simple.Shape;

public class Circle implements Shape {
    @Override
    public void draw() {
        System.out.println("Inside Circle::draw() method.");
    }
}
