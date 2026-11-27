# Gutenberg 3D Renderer

3D scene rendering pipeline in Java using **LWJGL 3.3.6**, **JOML 1.10.7**, and classic OpenGL fixed-function matrices (`GL_PROJECTION` and `GL_MODELVIEW`), depth testing, directional lighting, and viewport pixel capture (`int[]` in `0xAARRGGBB` format) for PNG export and 2D layer composition.

## Tech Stack

- **Java:** 25 (OpenJDK 25.0.4.1)
- **Build tool:** Maven
- **Graphics & Math:** LWJGL `3.3.6`, JOML `1.10.7`
- **Target environment:** macOS (`aarch64` / `x86_64`) and Linux/Windows via Maven profiles

## License

This project is licensed under the **GNU General Public License v3.0 (GPLv3)**. See the [LICENSE](LICENSE) file for the full text.

## Current Capabilities

- Builds scenes via `SceneBuilder` (`TerrainScene`, `AxisLine`, `SphereEntity`, `CylinderEntity`, `VerticalLight`).
- Loads `Camera` (`lookAt`) and `Projection` (`projectionMatrix` from `TerrainWindow`) into `GL_MODELVIEW` and `GL_PROJECTION`.
- Enables `GL_DEPTH_TEST` and configures directional lighting from `VerticalLight` for 3D geometry while keeping coordinate axes unlit.
- Renders coordinate axes, lit spheres, and oriented cylinders between 3D endpoints.
- Reads framebuffer pixels with `glReadPixels`, flips vertical row order (`y = 0` top), and stores packed `0xAARRGGBB` `int[]` pixels in `Viewport` for `PngExporter` or Java 2D (`Graphics2D`) layering.

## Build and Run

Compile with Maven and Run:

```bash
mvn clean package
java -XstartOnFirstThread --enable-native-access=ALL-UNNAMED -jar target/Gutenberg-0.1.0-SNAPSHOT-jar-with-dependencies.jar
