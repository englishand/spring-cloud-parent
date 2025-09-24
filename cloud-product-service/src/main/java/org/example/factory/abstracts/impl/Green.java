package org.example.factory.abstracts.impl;

import org.example.factory.abstracts.Color;

public class Green implements Color {
    @Override
    public void fill() {
        System.out.println("Inside Green::fill() method.");
    }
}
