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

import com.jorgegarnero.gutenberg.scene.SceneBuilder;
import com.jorgegarnero.gutenberg.scene.SceneBuilder.TerrainScene;
import java.nio.file.Path;
import org.joml.Vector3d;
import org.lwjgl.opengl.GL;

public final class Main {

    public static void main (String[] args) {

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

            Camera camera = new Camera (
                    new Vector3d ( 8.0, 6.0, 10.0 ),
                    new Vector3d ( 0.0, 0.0,  0.0 ),
                    new Vector3d ( 0.0, 1.0,  0.0 )
            ) ;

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
