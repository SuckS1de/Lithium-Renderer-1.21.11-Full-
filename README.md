# Lithium Renderer 1.21.11

A powerful custom rendering library for Minecraft Fabric, featuring advanced 2D and 3D rendering, MSDF fonts, GPU-powered visual effects and custom rendering pipelines.

# Renderer Architecture

## 2D Rendering System

### Render2D.java
Main 2D rendering interface. Provides access to all 2D rendering features, including shapes, outlines, blur, glow, textures and other visual effects.

### Render2DManager.java
Manages the 2D rendering pipeline, shader initialization, GPU resources and rendering operations.

### Rectangle Rendering
Handles rounded and standard rectangles with customizable dimensions, colors, corner radii and transparency.

### Outline Rendering
Renders outlined shapes with customizable thickness, colors, rounded corners and transparency.

### Arc Rendering
Provides circular arc rendering with adjustable radius, angles, thickness and colors.

### Blur Rendering
Implements Kawase Blur and other blur-based effects for smooth backgrounds and interface elements.

### Glow Rendering
Creates glowing visual effects with customizable colors, intensity, radius and transparency.

### Line Rendering
Provides line rendering utilities, including tapered lines and customizable line thickness.

### Texture Rendering
Handles texture rendering with customizable dimensions, colors, scaling and transparency.

### GIF Rendering
Provides GIF rendering support for animated textures and visual elements.

### Liquid Glass Rendering
Creates liquid glass effects with transparency, distortion, refraction and customizable visual parameters.

---

## 3D Rendering System

### Render3D.java
Main 3D rendering interface. Handles GPU rendering, matrices, lines, 3D wireframe cubes and geometric outlines.

### Render3DManager.java
Manages the 3D rendering pipeline, GPU resources, rendering initialization and drawing operations.

### Fill Rendering
Renders filled 3D geometric shapes with customizable colors, transparency and dimensions.

### 3D Glow Rendering
Provides glowing effects for 3D objects and geometric shapes.

### 3D Line Rendering
Handles 3D lines, geometric connections and wireframe rendering with customizable colors and thickness.

---

## MSDF Font System

### Msdf.java
Main MSDF rendering interface. Provides text rendering and access to advanced font effects.

### Msdf2D.java
Handles 2D MSDF text rendering through GPU-based rendering operations.

### MsdfFont.java
Represents an MSDF font and stores its font metrics, glyph information and atlas data.

### MsdfGlow2D.java
Provides glow effects for MSDF text with customizable colors and intensity.

### MsdfGlyph.java
Stores individual glyph data, including character codes, dimensions, UV coordinates, advance values and bearings.

### MsdfManager.java
Manages MSDF font initialization, loading and access to registered fonts.

### MsdfRegistry.java
Handles font registration and provides a centralized registry for available MSDF fonts.

---

## Initialization

### RenderLoader.java
Handles renderer initialization and prepares rendering systems and their required resources.

---

## Project Structure

```text
renderer/
├── msdf/
│   ├── Msdf.java
│   ├── Msdf2D.java
│   ├── MsdfFont.java
│   ├── MsdfGlow2D.java
│   ├── MsdfGlyph.java
│   ├── MsdfManager.java
│   └── MsdfRegistry.java
│
├── render2d/
│   ├── arc/
│   ├── blur/
│   ├── gif/
│   ├── glass/
│   ├── glow/
│   ├── line/
│   ├── outline/
│   ├── rectangle/
│   ├── texture/
│   ├── Render2D.java
│   └── Render2DManager.java
│
├── render3d/
│   ├── fill/
│   ├── glow/
│   ├── line/
│   ├── Render3D.java
│   └── Render3DManager.java
│
└── RenderLoader.java
```

## Requirements

- Minecraft 1.21.11
- Fabric Loader
- Fabric API
- Java 21+
- OpenGL-compatible graphics hardware

## License

See [LICENSE](LICENSE) for details.

---

**Lithium Renderer** — Advanced rendering technology for Minecraft.

## Community & Socials

Stay connected with Lithium Renderer and follow project updates.

- **Telegram:** https://t.me/LithiumUtils
- **Discord:** https://discord.gg/dZCK3nu2md

For updates, announcements, support and community discussions, join our social channels.
