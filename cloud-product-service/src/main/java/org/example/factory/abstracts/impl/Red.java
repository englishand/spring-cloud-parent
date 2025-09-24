package org.example.factory.abstracts.impl;

import org.example.factory.abstracts.Color;

public class Red implements Color {
    @Override
    public void fill() {
        System.out.println("Inside Red::fill() method.");
    }
}
