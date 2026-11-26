package com.jorgegarnero.gutenberg;

import java.util.Objects;

import org.joml.Matrix4d;
import org.joml.Vector3d;

public final class Camera {

    private static final double EPSILON_SQ = 1.0e-12;

    private final Vector3d eye    ;
    private final Vector3d to     ;
    private final Vector3d viewUp ;

    public Camera (Vector3d eye, Vector3d to, Vector3d viewUp) {

        Objects.requireNonNull (eye, "eye: mandatory");
        Objects.requireNonNull (to, "to: mandatory");
        Objects.requireNonNull (viewUp, "up: mandatory");

        var diff = new Vector3d (to).sub (eye) ;
        if ( diff.lengthSquared () < EPSILON_SQ ) {
            throw new IllegalArgumentException ( "eye & to are TOO close" ) ;
        }

        if (viewUp.lengthSquared () < EPSILON_SQ) {
            throw new IllegalArgumentException ( "viewUp is TOO small." ) ;
        }

        diff.normalize () ;
        var vUp  = new Vector3d (viewUp) ;
        vUp.normalize () ;

        var cruzado = diff.cross (vUp) ;
        if (cruzado.lengthSquared () < EPSILON_SQ) {
            throw new IllegalArgumentException ( "viewUp almost collinear with eye direction" ) ;
        }

        this.eye    = new Vector3d (eye)    ;
        this.to     = new Vector3d (to)     ;
        this.viewUp = new Vector3d (viewUp) ;

    }

    public Matrix4d lookAt () {
        return new Matrix4d ().lookAt (eye, to, viewUp) ;
    }
}