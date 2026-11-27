package com.jorgegarnero.gutenberg;

/*
 * Copyright (C) 2026 Jorge Julio Garnero
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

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
