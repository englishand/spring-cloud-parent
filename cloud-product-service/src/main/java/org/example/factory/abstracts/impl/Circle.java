package org.example.factory.abstracts.impl;

import org.example.factory.abstracts.Shape;

public class Circle implements Shape {
    @Override
    public void draw() {
        System.out.println("Inside Circle::draw() method.");
    }
}
