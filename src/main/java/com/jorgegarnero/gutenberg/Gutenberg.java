package com.jorgegarnero.gutenberg;

import org.joml.Vector3d;
import org.lwjgl.opengl.GL;

import java.nio.file.Path;

import static org.lwjgl.glfw.GLFW.GLFW_RESIZABLE;
import static org.lwjgl.glfw.GLFW.GLFW_VISIBLE;
import static org.lwjgl.glfw.GLFW.glfwCreateWindow;
import static org.lwjgl.glfw.GLFW.glfwDestroyWindow;
import static org.lwjgl.glfw.GLFW.glfwInit;
import static org.lwjgl.glfw.GLFW.glfwMakeContextCurrent;
import static org.lwjgl.glfw.GLFW.glfwTerminate;
import static org.lwjgl.glfw.GLFW.glfwWindowHint;
import static org.lwjgl.system.MemoryUtil.NULL;

public class Gutenberg {

    Viewport    viewport       ;
    Camera      camera         ;
    Projection  projection     ;
    Renderer    renderer       ;
    PngExporter pngExporter    ;
    long        window         ;
    double      pixelsPerMeter ;

    public Gutenberg (int width, int height, Vector3d eye, Vector3d to, Vector3d viewUp,
                      Projection.Mode mode, double near, double far, double windowDistance,
                      double pixelsPerMet) {

        viewport    = new Viewport    (width, height)   ;
        camera      = new Camera      (eye, to, viewUp) ;
        projection  = new Projection  (mode, near, far, windowDistance) ;
        renderer    = new Renderer    () ;
        pngExporter = new PngExporter () ;

        pixelsPerMeter = pixelsPerMet ;

        window = NULL ;

    }

    public void init () {

        if (!glfwInit ()) {
            throw new IllegalStateException ("Unable to initialize GLFW") ;
        }

        glfwWindowHint (GLFW_VISIBLE, 0) ;
        glfwWindowHint (GLFW_RESIZABLE, 0) ;

        window = glfwCreateWindow (viewport.getWidth (), viewport.getHeight (), "Gutenberg", NULL, NULL) ;
        if (window == NULL) {
            glfwTerminate () ;
            throw new IllegalStateException ("Failed to create GLFW window") ;
        }

        glfwMakeContextCurrent (window) ;
        GL.createCapabilities () ;

    }

    public void terminate () {

        glfwDestroyWindow (window) ;
        glfwTerminate () ;

    }

    public void print (SceneBuilder.TerrainScene scene, String pngFilename) {

        if (window == NULL)
            throw new IllegalStateException ("Not initialized.") ;

        renderer.render (scene, camera, projection, viewport, pixelsPerMeter) ;
        pngExporter.writePng (viewport, Path.of (pngFilename)) ;

    }

}
