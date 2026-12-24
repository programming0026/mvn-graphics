**English** | [Español](README.es.md)

# mvn-graphics

[![CI](https://github.com/programming0026/mvn-graphics/actions/workflows/ci.yml/badge.svg)](https://github.com/programming0026/mvn-graphics/actions/workflows/ci.yml)

## Introduction

A **Java 21** rewrite of the **BGI** graphics library (`graphics.h`) from Borland
Turbo C / WinBGI, using **SDL 3** through [LWJGL](https://www.lwjgl.org/).

It lets you port classic C graphics programs to Java almost line by line:

```c
// C / C++ with Borland BGI
int gd = DETECT, gm = VGA;
initgraph(&gd, &gm, "");
setcolor(YELLOW);
circle(320, 240, 100);
setfillstyle(SOLID_FILL, RED);
floodfill(320, 240, YELLOW);
outtextxy(10, 10, "Hello");
getch();
closegraph();
```

```java
// Java with SDL Graphics
import static com.juniverse.graphics.api.Bgi.*;

int gd = DETECT, gm = VGA;
initGraph(gd, gm, "");
setColor(BgiColor.YELLOW);
circle(320, 240, 100);
setFillStyle(FillPattern.SOLID, BgiColor.RED);
floodFill(320, 240, BgiColor.YELLOW);
outTextXY(10, 10, "Hello");
getch();
closeGraph();
```

| Folder | What it is |
|--------|------------|
| [`mvn-sdl-graphics`](mvn-sdl-graphics/README.md) | The `com.juniverse.graphics:sdl-graphics` **library**: the complete BGI API on top of SDL 3. It has no main program; it is used as a dependency. |
| [`mvn-sdl-graphics-examples`](mvn-sdl-graphics-examples/README.md) | **Example programs**: a menu, a demonstration of the library and ported classic Turbo C programs. It builds an executable jar. |

They are two independent Maven projects: the examples use the library installed in the
local Maven repository.

### Features

* **Complete BGI API:** shapes, fills with Borland's 12 patterns and user patterns,
  `floodFill`, `getPixel`/`putPixel`, XOR mode, `getImage`/`putImage`, text with 11 fonts,
  4 drawing pages with double buffering, 16-color palette and RGB colors, keyboard and mouse.
* **`initGraph(gd, gm, "")`** with Borland's drivers and modes, and
  `graphResult()`/`graphErrorMsg()`.
* **Resizable and maximizable window:** the drawing area grows with the window or is scaled.
* **8x8 bitmap font** with the 256 characters of DOS code page 437.
* **Image reading and writing:** BMP, PNG, JPG and GIF.
* **Windowless tests** with an in-memory platform (`FakePlatform`).

## Requirements

| Tool | Version |
|------|---------|
| JDK | 21 or later |
| Maven | 3.9 or later |
| SDL 3 | No need to install it: LWJGL ships the native binaries for Windows, Linux and macOS |
| Docker | Only for the SonarQube and OWASP analysis |

## Installation

```bash
git clone https://github.com/programming0026/mvn-graphics.git
cd mvn-graphics

# 1. Build, test and install the library
cd mvn-sdl-graphics
mvn clean install

# 2. Build the examples and open the menu
cd ../mvn-sdl-graphics-examples
mvn clean package
java -jar target/mvn-sdl-graphics-examples-1.0-0-all.jar
```

In the menu, pick an example with the keys `1` to `8`; `ESC` exits.

> **macOS:** SDL must run on the main thread. Use `java -XstartOnFirstThread -jar ...`.

To use the library in your own project, install it and add the dependency:

```xml
<dependency>
    <groupId>com.juniverse.graphics</groupId>
    <artifactId>sdl-graphics</artifactId>
    <version>2.0.0</version>
</dependency>
```

### Quality checks

Run them inside each project folder.

| Command | What it checks |
|---------|----------------|
| `mvn verify` | Tests, Checkstyle (`config/checkstyle.xml`) and a minimum of 80 % complexity coverage (JaCoCo) |
| `mvn -P mutation verify` | Mutation testing with PIT, minimum score 80 %; report in `target/pit-reports/index.html` |

## Swagger documentation

Not applicable: this is a desktop library and its examples, with no REST API.

## Architecture

* **Drawing is done in pure Java** on in-memory pixel pages. SDL 3 only creates the window,
  shows the visible page and delivers keyboard and mouse events. This way `getPixel`,
  `floodFill`, XOR mode and `getImage` work exactly as in BGI.
* **Layers:** the static `Bgi` facade, windows and the event cycle, drawing and text
  operations, rasterization algorithms, and the `Platform` port with its SDL adapter.
* **Conventions:** records live in `dto` packages, enums in `enums` and exceptions in
  `exception`; logs, exception messages, comments and Javadoc are in English.

The packages, the threading model and the differences with WinBGI are described in the
[library README](mvn-sdl-graphics/README.md).

## Diagrams

### Components

```mermaid
flowchart TD
    Program[Your program or an example] --> Facade[api: Bgi facade]
    Facade --> Windows[window: WindowManager, GraphicsWindow]
    Windows --> Operations[drawing, text, image, input]
    Operations --> Raster[raster: rasterizers and pixel pages]
    Windows --> Port[platform: Platform and Display]
    Sdl[platform.sdl: SdlPlatform, SdlDisplay] -. implements .-> Port
    Sdl --> Native[SDL 3 through LWJGL]
```

### Main classes

```mermaid
classDiagram
    BgiContext <|-- BgiWindows
    BgiWindows <|-- BgiDrawing
    BgiDrawing <|-- BgiStyles
    BgiStyles <|-- BgiText
    BgiText <|-- Bgi
    BgiContext --> WindowManager
    FrameScheduler <|.. WindowManager
    WindowManager *-- GraphicsWindow
    SurfaceObserver <|.. GraphicsWindow
    GraphicsWindow --> ShapeOperations
    GraphicsWindow --> FillOperations
    GraphicsWindow --> TextOperations
    GraphicsWindow --> ImageOperations
    ShapeOperations <|.. ShapeDrawer
    FillOperations <|.. FillDrawer
    TextOperations <|.. TextDrawer
    ImageOperations <|.. ImageTransfer
    GraphicsWindow --> Display
    WindowManager --> Platform
    Platform <|.. SdlPlatform
    Display <|.. SdlDisplay
```

### Drawing a circle

```mermaid
sequenceDiagram
    participant Program
    participant Bgi
    participant ShapeDrawer
    participant StrokePainter
    participant GraphicsWindow
    participant WindowManager
    participant Display
    Program->>Bgi: circle(x, y, radius)
    Bgi->>ShapeDrawer: circle(x, y, radius)
    ShapeDrawer->>StrokePainter: strokeArc(0 to 360 degrees)
    StrokePainter->>StrokePainter: plot the pixels on the active page
    ShapeDrawer->>GraphicsWindow: surfaceChanged()
    GraphicsWindow->>WindowManager: requestFrame()
    WindowManager->>Display: present(page) at most once per frame
```

## Continuous integration

The [`.github/workflows/ci.yml`](.github/workflows/ci.yml) workflow runs on every push or
pull request to `main`, and can also be launched by hand from the *Actions* tab.

* It builds and tests the library (`mvn clean install`) and then the examples
  (`mvn clean verify`) on Windows, Linux and macOS.
* The tests open no visible windows.
* It publishes the library jars and the executable examples jar as artifacts; if a test
  fails, it also publishes the reports.

## License

This project is distributed under the [MIT license](LICENSE).

## Author

**Java Universe**

Based on the API of the *Borland Graphics Interface* and of **WinBGIm 6.0** (2004), by Grant
Macklem, Gregory Schmelter, Alan Schmidt, Ivan Stashak and Michael Main (University of
Colorado at Boulder).
