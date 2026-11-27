package com.jorgegarnero.gutenberg;

/*
 * Copyright (C) 2026 Jorge Julio Garnero
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

import static org.lwjgl.opengl.GL11.GL_AMBIENT;
import static org.lwjgl.opengl.GL11.GL_COLOR_BUFFER_BIT;
import static org.lwjgl.opengl.GL11.GL_COLOR_MATERIAL;
import static org.lwjgl.opengl.GL11.GL_DEPTH_BUFFER_BIT;
import static org.lwjgl.opengl.GL11.GL_DEPTH_TEST;
import static org.lwjgl.opengl.GL11.GL_DIFFUSE;
import static org.lwjgl.opengl.GL11.GL_LIGHT0;
import static org.lwjgl.opengl.GL11.GL_LIGHTING;
import static org.lwjgl.opengl.GL11.GL_LINES;
import static org.lwjgl.opengl.GL11.GL_MODELVIEW;
import static org.lwjgl.opengl.GL11.GL_POSITION;
import static org.lwjgl.opengl.GL11.GL_PROJECTION;
import static org.lwjgl.opengl.GL11.GL_QUAD_STRIP;
import static org.lwjgl.opengl.GL11.GL_RGBA;
import static org.lwjgl.opengl.GL11.GL_TRIANGLE_FAN;
import static org.lwjgl.opengl.GL11.GL_UNSIGNED_BYTE;
import static org.lwjgl.opengl.GL11.glBegin;
import static org.lwjgl.opengl.GL11.glClear;
import static org.lwjgl.opengl.GL11.glClearColor;
import static org.lwjgl.opengl.GL11.glColor4d;
import static org.lwjgl.opengl.GL11.glDisable;
import static org.lwjgl.opengl.GL11.glEnable;
import static org.lwjgl.opengl.GL11.glEnd;
import static org.lwjgl.opengl.GL11.glLightfv;
import static org.lwjgl.opengl.GL11.glLoadMatrixd;
import static org.lwjgl.opengl.GL11.glMatrixMode;
import static org.lwjgl.opengl.GL11.glNormal3d;
import static org.lwjgl.opengl.GL11.glPopMatrix;
import static org.lwjgl.opengl.GL11.glPushMatrix;
import static org.lwjgl.opengl.GL11.glReadPixels;
import static org.lwjgl.opengl.GL11.glRotated;
import static org.lwjgl.opengl.GL11.glTranslated;
import static org.lwjgl.opengl.GL11.glVertex3d;
import static org.lwjgl.opengl.GL11.glViewport;

import com.jorgegarnero.gutenberg.scene.SceneBuilder.AxisLine;
import com.jorgegarnero.gutenberg.scene.SceneBuilder.ColorRgba;
import com.jorgegarnero.gutenberg.scene.SceneBuilder.CylinderEntity;
import com.jorgegarnero.gutenberg.scene.SceneBuilder.SphereEntity;
import com.jorgegarnero.gutenberg.scene.SceneBuilder.TerrainScene;
import com.jorgegarnero.gutenberg.scene.SceneBuilder.VerticalLight;
import java.nio.ByteBuffer;
import java.nio.DoubleBuffer;
import java.util.Objects;
import org.joml.AxisAngle4d;
import org.joml.Matrix4d;
import org.joml.Quaterniond;
import org.joml.Vector3d;
import org.lwjgl.BufferUtils;

public final class Renderer {

    private final DoubleBuffer matrixBuffer = BufferUtils.createDoubleBuffer ( 16 ) ;

    public void render (
            TerrainScene scene,
            Camera camera,
            Projection projection,
            Viewport viewport,
            double pixelsPerMeter
                       ) {

        Objects.requireNonNull ( scene, "scene: mandatory" ) ;
        Objects.requireNonNull ( camera, "camera: mandatory" ) ;
        Objects.requireNonNull ( projection, "projection: mandatory" ) ;
        Objects.requireNonNull ( viewport, "viewport: mandatory" ) ;

        TerrainWindow terrainWindow = viewport.calcTerrainWindow ( pixelsPerMeter ) ;

        Matrix4d view = camera.lookAt () ;
        Matrix4d proj = projection.projectionMatrix ( terrainWindow ) ;

        int width  = viewport.getWidth () ;
        int height = viewport.getHeight () ;

        glViewport ( 0, 0, width, height ) ;
        glClearColor ( 0.0f, 0.0f, 0.0f, 1.0f ) ;
        glClear ( GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT ) ;

        loadMatrix ( GL_PROJECTION, proj ) ;
        loadMatrix ( GL_MODELVIEW, view ) ;

        glEnable ( GL_DEPTH_TEST ) ;

        glDisable ( GL_LIGHTING ) ;
        for ( AxisLine axis : scene.axes () ) {
            renderAxis ( axis ) ;
        }

        configureLight ( scene.verticalLight () ) ;
        for ( SphereEntity sphere : scene.spheres () ) {
            renderSphere ( sphere, scene.verticalLight () ) ;
        }

        for ( CylinderEntity cylinder : scene.cylinders () ) {
            renderCylinder ( cylinder, scene.verticalLight () ) ;
        }
        glDisable ( GL_LIGHTING ) ;

        readPixelsIntoViewport ( viewport ) ;
    }

    private void configureLight ( VerticalLight light ) {
        if ( light == null ) {
            glDisable ( GL_LIGHTING ) ;
            return ;
        }

        glEnable ( GL_LIGHTING ) ;
        glEnable ( GL_LIGHT0 ) ;
        glEnable ( GL_COLOR_MATERIAL ) ;

        Vector3d dir = new Vector3d ( light.direction () ).normalize () ;
        // w = 0.0f indica luz direccional; en OpenGL GL_POSITION apunta hacia la fuente (-direction)
        float [] lightPos = { ( float ) -dir.x, ( float ) -dir.y, ( float ) -dir.z, 0.0f } ;
        float factor = ( float ) light.intensity () ;
        ColorRgba c = light.color () ;

        float [] diffuse = {
                ( float ) c.r () * factor,
                ( float ) c.g () * factor,
                ( float ) c.b () * factor,
                ( float ) c.a ()
        } ;
        float [] ambient = { 0.20f * factor, 0.20f * factor, 0.20f * factor, 1.0f } ;

        glLightfv ( GL_LIGHT0, GL_POSITION, lightPos ) ;
        glLightfv ( GL_LIGHT0, GL_DIFFUSE, diffuse ) ;
        glLightfv ( GL_LIGHT0, GL_AMBIENT, ambient ) ;
    }

    private void renderAxis ( AxisLine axis ) {
        ColorRgba c = axis.color () ;
        glBegin ( GL_LINES ) ;
        glColor4d ( c.r (), c.g (), c.b (), c.a () ) ;
        glVertex3d ( axis.start ().x, axis.start ().y, axis.start ().z ) ;
        glVertex3d ( axis.end ().x, axis.end ().y, axis.end ().z ) ;
        glEnd () ;
    }

    private void renderSphere ( SphereEntity sphere, VerticalLight light ) {
        Vector3d center = sphere.center () ;
        double radius = sphere.radius () ;
        ColorRgba c = sphere.color () ;
        int slices = 28 ;
        int stacks = 20 ;

        glPushMatrix () ;
        glTranslated ( center.x, center.y, center.z ) ;
        glColor4d ( c.r (), c.g (), c.b (), c.a () ) ;

        for ( int i = 0 ; i < stacks ; i++ ) {
            double lat0 = Math.PI * ( -0.5 + ( double ) i / stacks ) ;
            double z0 = Math.sin ( lat0 ) ;
            double zr0 = Math.cos ( lat0 ) ;

            double lat1 = Math.PI * ( -0.5 + ( double ) ( i + 1 ) / stacks ) ;
            double z1 = Math.sin ( lat1 ) ;
            double zr1 = Math.cos ( lat1 ) ;

            glBegin ( GL_QUAD_STRIP ) ;
            for ( int j = 0 ; j <= slices ; j++ ) {
                double lng = 2.0 * Math.PI * ( ( double ) j / slices ) ;
                double nx = Math.cos ( lng ) ;
                double ny = Math.sin ( lng ) ;

                glNormal3d ( nx * zr0, ny * zr0, z0 ) ;
                glVertex3d ( radius * nx * zr0, radius * ny * zr0, radius * z0 ) ;

                glNormal3d ( nx * zr1, ny * zr1, z1 ) ;
                glVertex3d ( radius * nx * zr1, radius * ny * zr1, radius * z1 ) ;
            }
            glEnd () ;
        }

        glPopMatrix () ;
    }

    private void renderCylinder ( CylinderEntity cylinder, VerticalLight light ) {
        Vector3d start = cylinder.start () ;
        Vector3d end = cylinder.end () ;
        Vector3d delta = new Vector3d ( end ).sub ( start ) ;
        double height = delta.length () ;
        if ( height <= 1e-9 ) {
            return ;
        }

        Vector3d axisDir = new Vector3d ( delta ).div ( height ) ;
        Quaterniond rot = new Quaterniond ().rotationTo ( new Vector3d ( 0.0, 1.0, 0.0 ), axisDir ) ;
        AxisAngle4d aa = new AxisAngle4d ( rot ) ;

        double radius = cylinder.radius () ;
        ColorRgba c = cylinder.color () ;
        int slices = 28 ;

        glPushMatrix () ;
        glTranslated ( start.x, start.y, start.z ) ;
        if ( Math.abs ( aa.angle ) > 1e-9 ) {
            glRotated ( Math.toDegrees ( aa.angle ), aa.x, aa.y, aa.z ) ;
        }
        glColor4d ( c.r (), c.g (), c.b (), c.a () ) ;

        glBegin ( GL_QUAD_STRIP ) ;
        for ( int i = 0 ; i <= slices ; i++ ) {
            double angle = 2.0 * Math.PI * ( ( double ) i / slices ) ;
            double nx = Math.cos ( angle ) ;
            double nz = Math.sin ( angle ) ;
            double px = radius * nx ;
            double pz = radius * nz ;

            glNormal3d ( nx, 0.0, nz ) ;
            glVertex3d ( px, 0.0, pz ) ;
            glVertex3d ( px, height, pz ) ;
        }
        glEnd () ;

        glBegin ( GL_TRIANGLE_FAN ) ;
        glNormal3d ( 0.0, 1.0, 0.0 ) ;
        glVertex3d ( 0.0, height, 0.0 ) ;
        for ( int i = 0 ; i <= slices ; i++ ) {
            double angle = 2.0 * Math.PI * ( ( double ) i / slices ) ;
            glVertex3d ( radius * Math.cos ( angle ), height, radius * Math.sin ( angle ) ) ;
        }
        glEnd () ;

        glBegin ( GL_TRIANGLE_FAN ) ;
        glNormal3d ( 0.0, -1.0, 0.0 ) ;
        glVertex3d ( 0.0, 0.0, 0.0 ) ;
        for ( int i = slices ; i >= 0 ; i-- ) {
            double angle = 2.0 * Math.PI * ( ( double ) i / slices ) ;
            glVertex3d ( radius * Math.cos ( angle ), 0.0, radius * Math.sin ( angle ) ) ;
        }
        glEnd () ;

        glPopMatrix () ;
    }

    private void loadMatrix ( int matrixMode, Matrix4d matrix ) {
        glMatrixMode ( matrixMode ) ;
        matrixBuffer.clear () ;
        matrix.get ( matrixBuffer ) ;
        matrixBuffer.rewind () ;
        glLoadMatrixd ( matrixBuffer ) ;
    }

    private void readPixelsIntoViewport ( Viewport vp ) {

        //--- m = 4 * vp.getWidth * vp.getHeight, throwing ArithmeticException if overflows int.
        int m = Math.multiplyExact ( 4, Math.multiplyExact ( vp.getWidth (), vp.getHeight () ) ) ;

        ByteBuffer buff = BufferUtils.createByteBuffer ( m ) ;

        //--- buff <-- openGl frame.
        glReadPixels ( 0, 0, vp.getWidth (), vp.getHeight (), GL_RGBA, GL_UNSIGNED_BYTE, buff ) ;

        //--- vp.pixels <-- buff. Clever copy.
        for ( int y = 0 ; y < vp.getHeight () ; y++ ) {

            int glRow = vp.getHeight () - 1 - y ;
            for ( int x = 0 ; x < vp.getWidth () ; x++ ) {

                int idx = ( glRow * vp.getWidth () + x ) * 4 ;

                int r = buff.get ( idx )     & 0xFF ;
                int g = buff.get ( idx + 1 ) & 0xFF ;
                int b = buff.get ( idx + 2 ) & 0xFF ;
                int a = buff.get ( idx + 3 ) & 0xFF ;

                vp.getPixels () [ y * vp.getWidth () + x ] = ( a << 24 ) | ( r << 16 ) | ( g << 8 ) | b ;
            }
        }
    }

}
