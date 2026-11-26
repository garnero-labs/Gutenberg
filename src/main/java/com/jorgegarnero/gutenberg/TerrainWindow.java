package com.jorgegarnero.gutenberg;

public final class TerrainWindow {

    private final double width  ;
    private final double height ;

    public TerrainWindow (double width, double height) {

        if (!Double.isFinite (width) || width <= 0.0) {
            throw new IllegalArgumentException ("width must be a positive finite number") ;
        }

        if (!Double.isFinite (height) || height <= 0.0) {
            throw new IllegalArgumentException ("height must be a positive finite number") ;
        }

        this.width  = width  ;
        this.height = height ;

    }

    public double getWidth () {
        return width ;
    }

    public double getHeight () {
        return height ;
    }

}