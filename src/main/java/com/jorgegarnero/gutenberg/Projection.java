package com.jorgegarnero.gutenberg;

/*
 * Copyright (C) 2026 Jorge Julio Garnero
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

import java.util.Objects;
import org.joml.Matrix4d;

public final class Projection {

    public enum Mode {
        ORTHOGRAPHIC,
        PERSPECTIVE
    }

    private final Mode   mode           ;
    private final double near           ;
    private final double far            ;
    private final double windowDistance ;

    public Projection (Mode mode, double near, double far, double windowDistance) {

        Objects.requireNonNull (mode, "mode: mandatory") ;

        if (!Double.isFinite (near) || !Double.isFinite (far) || near <= 0.0 || far <= near) {
            throw new IllegalArgumentException ("near and far must be finite with 0 < near < far") ;
        }

        if (!Double.isFinite (windowDistance) || windowDistance <= 0.0) {
            throw new IllegalArgumentException ("windowDistance must be a positive finite number") ;
        }

        this.mode           = mode           ;
        this.near           = near           ;
        this.far            = far            ;
        this.windowDistance = windowDistance ;

    }

    public Mode getMode () {
        return mode ;
    }

    public double getNear () {
        return near ;
    }

    public double getFar () {
        return far ;
    }

    public double getWindowDistance () {
        return windowDistance ;
    }

    public Matrix4d projectionMatrix (TerrainWindow terrainWindow) {

        Objects.requireNonNull (terrainWindow, "terrainWindow: mandatory") ;

        double halfW = 0.5 * terrainWindow.getWidth  () ;
        double halfH = 0.5 * terrainWindow.getHeight () ;

        if (mode == Mode.ORTHOGRAPHIC) {
            return new Matrix4d ().ortho (-halfW, halfW, -halfH, halfH, near, far) ;
        }

        double fovY = 2.0 * Math.atan2 (halfH, windowDistance) ;
        double aspect = terrainWindow.getWidth () / terrainWindow.getHeight () ;
        return new Matrix4d ().perspective (fovY, aspect, near, far) ;

    }

}
