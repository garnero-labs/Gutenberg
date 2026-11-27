package com.jorgegarnero.gutenberg.scene;

/*
 * Copyright (C) 2026 Jorge Julio Garnero
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

import java.util.List;
import org.joml.Vector3d;

public final class SceneBuilder {

    public static final double DEFAULT_AXIS_LENGTH = 5.0;

    public record ColorRgba ( double r, double g, double b, double a ) { }

    public record SphereEntity (
            String name,
            Vector3d center,
            double radius,
            ColorRgba color
    ) { }

    public record CylinderEntity (
            String name,
            Vector3d start,
            Vector3d end,
            double radius,
            ColorRgba color
    ) { }

    public record AxisLine (
            String axisName,
            Vector3d start,
            Vector3d end,
            ColorRgba color
    ) { }

    public record VerticalLight (
            Vector3d direction,
            ColorRgba color,
            double intensity
    ) { }

    public record TerrainScene (
            List<SphereEntity> spheres,
            List<CylinderEntity> cylinders,
            List<AxisLine> axes,
            VerticalLight verticalLight
    ) { }

    public TerrainScene buildDefaultScene () {
        double axisLength = DEFAULT_AXIS_LENGTH;

        SphereEntity redSphere = new SphereEntity (
                "red-sphere",
                new Vector3d ( -1.5, 1.0, 0.0 ),
                0.75,
                new ColorRgba ( 0.90, 0.12, 0.12, 1.0 )
        );

        CylinderEntity blueCylinder = new CylinderEntity (
                "blue-cylinder",
                new Vector3d ( 0.5, 0.2, 0.0 ),
                new Vector3d ( 2.8, 1.8, 0.5 ),
                0.35,
                new ColorRgba ( 0.12, 0.25, 0.92, 1.0 )
        );

        List<AxisLine> axes = List.of (
                new AxisLine (
                        "X",
                        new Vector3d ( 0.0, 0.0, 0.0 ),
                        new Vector3d ( axisLength, 0.0, 0.0 ),
                        new ColorRgba ( 1.0, 0.0, 0.0, 1.0 )
                ),
                new AxisLine (
                        "Y",
                        new Vector3d ( 0.0, 0.0, 0.0 ),
                        new Vector3d ( 0.0, axisLength, 0.0 ),
                        new ColorRgba ( 0.0, 1.0, 0.0, 1.0 )
                ),
                new AxisLine (
                        "Z",
                        new Vector3d ( 0.0, 0.0, 0.0 ),
                        new Vector3d ( 0.0, 0.0, axisLength ),
                        new ColorRgba ( 0.0, 0.0, 1.0, 1.0 )
                )
                                      );

        VerticalLight verticalLight = new VerticalLight (
                new Vector3d ( 0.0, -1.0, 0.0 ).normalize (),
                new ColorRgba ( 1.0, 1.0, 1.0, 1.0 ),
                1.0
        );

        return new TerrainScene (
                List.of ( redSphere ),
                List.of ( blueCylinder ),
                axes,
                verticalLight
        );
    }
}
