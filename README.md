# Java Swing Image Processor

A desktop image editor built in Java (Swing/AWT) featuring RGB pixel manipulation, interactive cropping, undo history, and a shape-based **Filter Stamp** tool.

## Features
- **Color & orientation filters:** Red-Blue swap, grayscale (black & white), no-green channel mode, 90° clockwise rotation, horizontal flip, and slider-based brightness adjustment.
- **Interactive cropping:** Click-and-drag selection overlay with bounds validation.
- **Filter Stamp mode:** Preview and stamp localized filters (`redBlueSwap`, `blackAndWhite`, `noGreen`) using **Circle**, **Rectangle**, **Triangle** (polygon), and **Star** (10-point polygon + ray-casting hit detection) masks with adjustable size.
- **Undo stack & file I/O:** Snapshot-based undo history (`ArrayList<Image>`) plus file open/save dialogs.

## Project Structure
- `src/assign11/ImageProcessorProgram.java` — Entry point (`main`) launching the application window.
- `src/assign11/ImageProcessorFrame.java` — Main `JFrame`, menus, sliders, stamp controls, and undo state management.
- `src/assign11/ImagePanel.java` — Custom `JPanel` rendering, crop/stamp previews, mouse listeners, and point-in-polygon checks.
- `src/assign11/Image.java` — 2D `Pixel[][]` image representation and filter/crop/copy operations.
- `src/assign11/Pixel.java` — Immutable-style RGB pixel wrapper and packed-RGB helper.

## Running Locally
1. Clone the repository.
2. Compile all sources in `src/assign11` with JDK 8+ (e.g., `javac -d out src/assign11/*.java`).
3. Run `java -cp out assign11.ImageProcessorProgram`.

## Credits & Known Issues
- Developed collaboratively as an OOP course final project (Prof. Martin, Caleb Clark, and Ben Smith-Quiroz).
- **Known issues to fix:** `Image.noGreenFilter()` currently preserves the green channel instead of zeroing it; `Pixel.getBlueAmount()` has a stale Javadoc comment; `stampPanel` attachment and undo-stack indexing warrant a cleanup pass.
