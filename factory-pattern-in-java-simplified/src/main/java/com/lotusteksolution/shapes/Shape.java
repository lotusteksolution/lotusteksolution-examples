package com.lotusteksolution.shapes;

public sealed interface Shape permits Circle, Rectangle, Square {
    double area();
}
