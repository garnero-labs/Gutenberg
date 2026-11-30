package com.jorgegarnero.gutenberg;

/*
 * Copyright (C) 2026 Jorge Julio Garnero
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

import static org.lwjgl.glfw.GLFW.GLFW_RESIZABLE;
import static org.lwjgl.glfw.GLFW.GLFW_VISIBLE;
import static org.lwjgl.glfw.GLFW.glfwCreateWindow;
import static org.lwjgl.glfw.GLFW.glfwDestroyWindow;
import static org.lwjgl.glfw.GLFW.glfwInit;
import static org.lwjgl.glfw.GLFW.glfwMakeContextCurrent;
import static org.lwjgl.glfw.GLFW.glfwTerminate;
import static org.lwjgl.glfw.GLFW.glfwWindowHint;
import static org.lwjgl.system.MemoryUtil.NULL;

import com.jorgegarnero.gutenberg.SceneBuilder.TerrainScene;
import java.nio.file.Path;
import org.joml.Vector3d;
import org.lwjgl.opengl.GL;

public final class Main {

    public static void main (String [] args) {

        int w = 800 ;
        int h = 600 ;
        Vector3d eye    = new Vector3d (6,6,6) ;
        Vector3d to     = new Vector3d (0,0,0) ;
        Vector3d viewUp = new Vector3d (0,0,1) ;
        Projection proj = new Projection (Projection.Mode.PERSPECTIVE, 0.1, 100.0, 5.0) ;
        double pixelsPerMeter = 50.0 ;

        Gutenberg gutenberg = new Gutenberg (w, h, eye, to, viewUp, Projection.Mode.PERSPECTIVE,
                                             0.1, 100.0, 5.0, pixelsPerMeter) ;

        gutenberg.init () ;
        TerrainScene scene = new SceneBuilder ().buildDefaultScene () ;
        try {
            gutenberg.print (scene, "second-scene.png") ;
        } finally {
            gutenberg.terminate () ;
        }

    }

    public static void mainOld (String [] args) {

        int width  = 800 ;
        int height = 600 ;

        if (!glfwInit ()) {
            throw new IllegalStateException ("Unable to initialize GLFW") ;
        }

        glfwWindowHint (GLFW_VISIBLE, 0) ;
        glfwWindowHint (GLFW_RESIZABLE, 0) ;

        long window = glfwCreateWindow (width, height, "Gutenberg", NULL, NULL) ;
        if (window == NULL) {
            glfwTerminate () ;
            throw new IllegalStateException ("Failed to create GLFW window") ;
        }

        try {
            glfwMakeContextCurrent (window) ;
            GL.createCapabilities () ;

            SceneBuilder builder = new SceneBuilder () ;
            TerrainScene scene = builder.buildDefaultScene () ;

            double length = 6 ;
            Vector3d eye      = new Vector3d (length, length, length) ;
            Vector3d toOrigin = new Vector3d (0,0,0) ;
            Vector3d viewUp   = new Vector3d (0,0,1) ;

            Camera camera = new Camera (eye, toOrigin, viewUp) ;

            Projection projection = new Projection (
                    Projection.Mode.PERSPECTIVE,
                    0.1,
                    100.0,
                    5.0
            ) ;

            Viewport viewport = new Viewport (width, height) ;
            Renderer renderer = new Renderer () ;

            renderer.render (scene, camera, projection, viewport, 50.0) ;

            new PngExporter ().writePng (viewport, Path.of ("first-scene.png")) ;

        } finally {
            glfwDestroyWindow (window) ;
            glfwTerminate () ;
        }

    }

}
