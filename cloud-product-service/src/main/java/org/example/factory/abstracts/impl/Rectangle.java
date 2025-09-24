package org.example.factory.abstracts.impl;

import org.example.factory.abstracts.Shape;

public class Rectangle implements Shape {
    @Override
    public void draw() {
        System.out.println("Inside Rectangle::draw() method.");
    }
}
