package com.jorgegarnero.gutenberg ;

/*
 * Copyright (C) 2026 Jorge Julio Garnero
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

import java.io.IOException ;
import java.nio.ByteBuffer ;
import java.nio.file.Files ;
import java.nio.file.Path ;
import java.util.Objects ;
import org.lwjgl.BufferUtils ;
import org.lwjgl.stb.STBImageWrite ;

public final class PngExporter {

    public void writePng (Viewport viewport, Path outputPath) {

        Objects.requireNonNull (viewport, "viewport: mandatory") ;
        Objects.requireNonNull (outputPath, "outputPath: mandatory") ;

        int width    = viewport.getWidth () ;
        int height   = viewport.getHeight () ;
        int[] pixels = viewport.getPixels () ;

        var m = Math.multiplyExact (4, Math.multiplyExact (width, height)) ;
        ByteBuffer out = BufferUtils.createByteBuffer (m) ;

        for (int i = 0 ; i < pixels.length ; i++) {
            int argb = pixels[i] ;
            int a    = (argb >>> 24) & 0xFF ;
            int r    = (argb >>> 16) & 0xFF ;
            int g    = (argb >>> 8)  & 0xFF ;
            int b    =  argb         & 0xFF ;
            out.put ((byte) r) ;
            out.put ((byte) g) ;
            out.put ((byte) b) ;
            out.put ((byte) a) ;
        }

        out.flip () ;

        Path normalized = outputPath.toAbsolutePath ().normalize () ;

        try {
            Path parent = normalized.getParent () ;
            if (parent != null) {
                Files.createDirectories (parent) ;
            }
        } catch (IOException e) {
            throw new IllegalStateException ("Failed to create output directory for: " + normalized, e) ;
        }

        boolean ok = STBImageWrite.stbi_write_png (
                normalized.toString (),
                width,
                height,
                4,
                out,
                width * 4
                                                  ) ;

        if (!ok) {
            throw new IllegalStateException ("Failed to write PNG file: " + normalized) ;
        }

    }

}
