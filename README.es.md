[English](README.md) | **Español**

# mvn-graphics

[![CI](https://github.com/programming0026/mvn-graphics/actions/workflows/ci.yml/badge.svg)](https://github.com/programming0026/mvn-graphics/actions/workflows/ci.yml)

## Introducción

Reescritura en **Java 21** de la biblioteca gráfica **BGI** (`graphics.h`) de Borland
Turbo C / WinBGI, usando **SDL 3** a través de [LWJGL](https://www.lwjgl.org/).

Permite portar casi línea por línea los programas gráficos clásicos de C a Java:

```c
// C / C++ con Borland BGI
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
// Java con SDL Graphics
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

| Carpeta | Qué es |
|---------|--------|
| [`mvn-sdl-graphics`](mvn-sdl-graphics/README.es.md) | La **biblioteca** `com.juniverse.graphics:sdl-graphics`: la API BGI completa sobre SDL 3. No tiene programa principal; se usa como dependencia. |
| [`mvn-sdl-graphics-examples`](mvn-sdl-graphics-examples/README.es.md) | **Programas de ejemplo**: un menú, una demostración de la biblioteca y programas clásicos de Turbo C portados. Genera un jar ejecutable. |

Son dos proyectos Maven independientes: los ejemplos usan la biblioteca instalada en el
repositorio local de Maven.

### Características

* **API BGI completa:** figuras, rellenos con los 12 patrones de Borland y patrones de
  usuario, `floodFill`, `getPixel`/`putPixel`, modo XOR, `getImage`/`putImage`, texto con
  11 fuentes, 4 páginas de dibujo con doble búfer, paleta de 16 colores y colores RGB,
  teclado y mouse.
* **`initGraph(gd, gm, "")`** con los controladores y modos de Borland, y
  `graphResult()`/`graphErrorMsg()`.
* **Ventana redimensionable y maximizable:** el área de dibujo crece con la ventana o se escala.
* **Fuente de mapa de bits 8x8** con los 256 caracteres de la página de códigos 437 de DOS.
* **Lectura y escritura de imágenes:** BMP, PNG, JPG y GIF.
* **Pruebas sin ventanas** con una plataforma en memoria (`FakePlatform`).

## Requisitos

| Herramienta | Versión |
|-------------|---------|
| JDK | 21 o superior |
| Maven | 3.9 o superior |
| SDL 3 | No hay que instalarlo: LWJGL trae los binarios nativos para Windows, Linux y macOS |
| Docker | Solo para el análisis con SonarQube y OWASP |

## Instalación

```bash
git clone https://github.com/programming0026/mvn-graphics.git
cd mvn-graphics

# 1. Compilar, probar e instalar la biblioteca
cd mvn-sdl-graphics
mvn clean install

# 2. Compilar los ejemplos y abrir el menú
cd ../mvn-sdl-graphics-examples
mvn clean package
java -jar target/mvn-sdl-graphics-examples-1.0-0-all.jar
```

En el menú se elige un ejemplo con las teclas `1` a `8`; `ESC` sale.

> **macOS:** SDL debe ejecutarse en el hilo principal. Use `java -XstartOnFirstThread -jar ...`.

Para usar la biblioteca en un proyecto propio, instálela y agregue la dependencia:

```xml
<dependency>
    <groupId>com.juniverse.graphics</groupId>
    <artifactId>sdl-graphics</artifactId>
    <version>2.0.0</version>
</dependency>
```

### Controles de calidad

Se ejecutan dentro de la carpeta de cada proyecto.

| Comando | Qué comprueba |
|---------|---------------|
| `mvn verify` | Pruebas, Checkstyle (`config/checkstyle.xml`) y un mínimo de 80 % de cobertura de complejidad (JaCoCo) |
| `mvn -P mutation verify` | Pruebas de mutación con PIT, puntuación mínima de 80 %; reporte en `target/pit-reports/index.html` |

## Documentación de Swagger

No aplica: es una biblioteca de escritorio y sus ejemplos, sin API REST.

## Arquitectura

* **El dibujo se hace en Java puro** sobre páginas de píxeles en memoria. SDL 3 solo crea la
  ventana, muestra la página visible y entrega los eventos de teclado y mouse. Así
  `getPixel`, `floodFill`, el modo XOR y `getImage` funcionan exactamente como en BGI.
* **Capas:** la fachada estática `Bgi`, las ventanas y el ciclo de eventos, las operaciones
  de dibujo y texto, los algoritmos de rasterizado y el puerto `Platform` con su adaptador SDL.
* **Convenciones:** los records van en paquetes `dto`, los enums en `enums` y las
  excepciones en `exception`; logs, mensajes de excepción, comentarios y Javadoc en inglés.

Los paquetes, el modelo de hilos y las diferencias con WinBGI están en el
[README de la biblioteca](mvn-sdl-graphics/README.es.md).

## Diagramas

### Componentes

```mermaid
flowchart TD
    Program[Su programa o un ejemplo] --> Facade[api: fachada Bgi]
    Facade --> Windows[window: WindowManager, GraphicsWindow]
    Windows --> Operations[drawing, text, image, input]
    Operations --> Raster[raster: rasterizadores y páginas de píxeles]
    Windows --> Port[platform: Platform y Display]
    Sdl[platform.sdl: SdlPlatform, SdlDisplay] -. implementa .-> Port
    Sdl --> Native[SDL 3 mediante LWJGL]
```

### Clases principales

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

### Dibujar un círculo

```mermaid
sequenceDiagram
    participant Programa
    participant Bgi
    participant ShapeDrawer
    participant StrokePainter
    participant GraphicsWindow
    participant WindowManager
    participant Display
    Programa->>Bgi: circle(x, y, radius)
    Bgi->>ShapeDrawer: circle(x, y, radius)
    ShapeDrawer->>StrokePainter: strokeArc(de 0 a 360 grados)
    StrokePainter->>StrokePainter: pinta los píxeles en la página activa
    ShapeDrawer->>GraphicsWindow: surfaceChanged()
    GraphicsWindow->>WindowManager: requestFrame()
    WindowManager->>Display: present(page) como máximo una vez por cuadro
```

## Integración continua

El flujo [`.github/workflows/ci.yml`](.github/workflows/ci.yml) se ejecuta con cada push o
pull request a `main`, y también se puede lanzar a mano desde la pestaña *Actions*.

* Compila y prueba la biblioteca (`mvn clean install`) y luego los ejemplos
  (`mvn clean verify`) en Windows, Linux y macOS.
* Las pruebas no abren ventanas visibles.
* Publica como artefactos los jars de la biblioteca y el jar ejecutable de los ejemplos; si
  alguna prueba falla, también publica los reportes.

## Licencia

Este proyecto se distribuye bajo la [licencia MIT](LICENSE).

## Autor

**Java Universe**

Basado en la API de la *Borland Graphics Interface* y de **WinBGIm 6.0** (2004), de Grant
Macklem, Gregory Schmelter, Alan Schmidt, Ivan Stashak y Michael Main (Universidad de
Colorado en Boulder).
