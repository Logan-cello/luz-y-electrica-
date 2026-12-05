# NEXO · Gestión de redes de servicios con grafos (Java 21)

Aplicación de escritorio para modelar una red de agua o eléctrica como grafo, simular fallas, consultar el servicio de cada dispositivo, priorizar reparaciones, detectar puntos vulnerables y estimar la entrega de capacidad. Usa **Java 21 + Swing/Graphics2D**, no necesita librerías externas y conserva el menú de consola original.

La interfaz gráfica es el modo de inicio predeterminado.

## Compilar y ejecutar

Requisito: JDK 21.

### Windows (PowerShell)

```powershell
New-Item -ItemType Directory -Force .\out | Out-Null
$archivosJava = Get-ChildItem .\src -Recurse -Filter *.java | ForEach-Object { $_.FullName }
javac -encoding UTF-8 -d .\out $archivosJava

java -cp .\out redes.app.Main
```

### macOS o Linux (Bash)

```bash
mkdir -p out
javac -encoding UTF-8 -d out $(find src -name '*.java')

java -cp out redes.app.Main
```

### Opciones de inicio

| Comando | Resultado |
|---|---|
| `java -cp out redes.app.Main [archivo]` | Interfaz gráfica (por defecto). |
| `java -cp out redes.app.Main --consola [archivo]` | Menú interactivo original en consola. |
| `java -cp out redes.app.Main --demo [archivo]` | Reporte automático completo y salida. |
| `java -cp out redes.app.Main --ayuda` | Ayuda de línea de comandos. |

Sin archivo se usa `datos/red_agua.txt`. Si el sistema no tiene escritorio disponible, la aplicación cae automáticamente al menú de consola.

## Interfaz gráfica

- **Cabecera:** red activa, estado global, menú **Red**, **Nueva falla**, **Reparar**, **Análisis**, ayuda y ajustes.
- **Panel izquierdo:** fuentes, consumidores, conexiones, dispositivos afectados, cobertura y fallas activas.
- **Mapa central:** grafo real con zoom, pan, selección, tooltips y cinco modos:
  - **General:** topología y estado.
  - **Servicio:** cobertura y presión/tensión residual.
  - **Fallas:** componentes fuera de servicio y dispositivos afectados.
  - **Flujo:** capacidad entregada por dispositivo.
  - **Vulnerabilidad:** puentes y puntos de articulación.
- **Panel derecho:** detalle contextual del nodo o conexión seleccionados y acciones disponibles.
- **Barra inferior:** estado de la operación, cobertura, fallas y zoom.

Arrastrar un nodo solo cambia su posición visual; la topología, las fallas y los cálculos no se alteran. Los cambios de la sesión no se guardan en el archivo de datos.

### Atajos

| Atajo | Acción |
|---|---|
| `Ctrl+O` | Cargar red. |
| `Ctrl+N` | Registrar falla. |
| `Ctrl+R` | Reparar componente. |
| `Ctrl+A` | Abrir centro de análisis. |
| `Ctrl+1` … `Ctrl+5` | General, Servicio, Fallas, Flujo, Vulnerabilidad. |
| `F1` | Centro de ayuda. |
| `Esc` | Quitar selección. |
| `R` (mapa enfocado) | Reorganizar el mapa. |
| `0` / `+` / `−` | Ajustar / acercar / alejar. |

Rueda: zoom · Arrastrar el fondo: desplazar · Arrastrar un nodo: reubicarlo · Doble clic: enfocar · Clic: seleccionar.

## Estructura

| Paquete / clase | Rol |
|---|---|
| `redes.modelo.Nodo`, `Arista` | Vértices y aristas inmutables (records). |
| `redes.modelo.Grafo` | Lista de adyacencia no dirigida; admite aristas paralelas. |
| `redes.modelo.Escenario` | Conjunto inmutable de fallas para simular escenarios. |
| `redes.modelo.Red` | Grafo, parámetros físicos, unidades y escenario vigente. |
| `redes.io.CargadorRed` | Carga estructurada desde archivo de texto. |
| `redes.algoritmos.Servicio` | Dijkstra multi-fuente que maximiza presión/tensión residual. |
| `redes.algoritmos.PlanReparacion` | Heurística voraz por dispositivos restablecidos. |
| `redes.algoritmos.Vulnerabilidad` | Tarjan: puentes y puntos de articulación + impacto real. |
| `redes.algoritmos.FlujoCapacidad` | Edmonds–Karp con capacidades de aristas y nodos. |
| `redes.app.Main`, `RedesApp` | Entrada, selección de modo y arranque de la GUI. |
| `redes.app.MapaRed`, `Reportes` | Mapa y reportes de la consola original. |
| `redes.ui.*` | Tema, controlador, componentes, layout y vistas Swing. |

`ControladorRed` ejecuta la carga y las operaciones pesadas fuera del hilo de eventos y actualiza la vista con `SwingWorker`. `AnalisisRed` orquesta los algoritmos existentes sin reimplementar sus fórmulas.

## Alcance y límites

- Herramienta académica de grafos con reglas simplificadas; no es una simulación hidráulica o eléctrica de ingeniería.
- El plan de reparación es voraz: no garantiza el óptimo global.
- El análisis de vulnerabilidad estudia el diseño sin las fallas registradas.
- La simulación de capacidad solo incluye dispositivos conectados según `Servicio`.
- No hay persistencia: editar el archivo y volver a cargarlo es la forma de conservar cambios.
- Los costos de reparación son valores de comparación, no precios monetarios.

## Documentación

- [Guía completa del proyecto](redes-grafos/redes-grafos/ayuda.md): interfaz, atajos, algoritmos, formato de datos y preguntas frecuentes.
- [README del proyecto](redes-grafos/redes-grafos/README.md): inicio rápido y resumen técnico.
