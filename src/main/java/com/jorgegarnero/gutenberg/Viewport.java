package com.jorgegarnero.gutenberg;

/*
 * Copyright (C) 2026 Jorge Julio Garnero
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

public final class Viewport {

    private final int       width  ;
    private final int       height ;
    private final int []    pixels ;

    public Viewport (int width, int height) {

        if (width <= 0) {
            throw new IllegalArgumentException ("width must be positive") ;
        }

        if (height <= 0) {
            throw new IllegalArgumentException ("height must be positive") ;
        }

        this.width  = width  ;
        this.height = height ;
        this.pixels = new int [Math.multiplyExact (width, height)] ;

    }

    public TerrainWindow calcTerrainWindow (double pixelsPerMeter) {

        if (!Double.isFinite (pixelsPerMeter) || pixelsPerMeter <= 0.0) {
            throw new IllegalArgumentException ("pixelsPerMeter must be a positive finite number") ;
        }

        double terrainWidth  = width  / pixelsPerMeter ;
        double terrainHeight = height / pixelsPerMeter ;

        return new TerrainWindow (terrainWidth, terrainHeight) ;

    }

    public int getWidth () {
        return width ;
    }

    public int getHeight () {
        return height ;
    }

    public int[] getPixels () {
        return pixels ;
    }

    public void setPixel (int x, int y, int argb) {

        if (x < 0 || x >= width) {
            throw new IndexOutOfBoundsException ("x out of bounds: " + x) ;
        }

        if (y < 0 || y >= height) {
            throw new IndexOutOfBoundsException ("y out of bounds: " + y) ;
        }

        pixels[y * width + x] = argb ;

    }

    public int getPixel (int x, int y) {

        if (x < 0 || x >= width) {
            throw new IndexOutOfBoundsException ("x out of bounds: " + x) ;
        }

        if (y < 0 || y >= height) {
            throw new IndexOutOfBoundsException ("y out of bounds: " + y) ;
        }

        return pixels[y * width + x] ;

    }

    public void clear (int argb) {
        java.util.Arrays.fill (pixels, argb) ;
    }

}
