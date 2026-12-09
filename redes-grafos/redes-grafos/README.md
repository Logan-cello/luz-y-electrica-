# NEXO · monitor de redes de servicio

Aplicación de escritorio para explorar, simular y reparar una red de servicios representada como grafo. Está escrita en **Java 21** con **Swing y Graphics2D**, sin dependencias externas ni Maven/Gradle, y conserva el modelo, la carga, los algoritmos y el menú de consola del proyecto original.

La interfaz gráfica es el modo de inicio predeterminado. El menú de consola sigue disponible con `--consola`.

## Inicio rápido

Requisito: **JDK 21** (`java --version` y `javac --version`).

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

### Modos de ejecución

| Comando | Resultado |
|---|---|
| `java -cp out redes.app.Main` | Abre la interfaz gráfica con `datos/red_agua.txt` si existe. |
| `java -cp out redes.app.Main ruta/red.txt` | Abre la interfaz gráfica con otro archivo de red. |
| `java -cp out redes.app.Main datos/red_electrica.txt` | Abre la interfaz gráfica con la red eléctrica de ejemplo. |
| `java -cp out redes.app.Main --consola` | Abre el menú interactivo original en la terminal. |
| `java -cp out redes.app.Main --demo` | Imprime el mapa y todos los reportes, y termina. |
| `java -cp out redes.app.Main --ayuda` | Muestra el uso y las opciones disponibles. |

Si no hay un entorno gráfico, la aplicación avisa y cae automáticamente al menú de consola. La guía completa está en [ayuda.md](ayuda.md).

## La interfaz

- **Cabecera:** marca, red activa, estado global, menú **Red**, registro de fallas, reparación, centro de análisis, plan de reparación, ayuda y ajustes.
- **Panel izquierdo:** métricas de la red, cobertura del servicio y fallas activas.
- **Mapa central:** nodos y conexiones reales, zoom, desplazamiento, selección, tooltips y cinco modos visuales: General, Servicio, Fallas, Flujo y Vulnerabilidad.
- **Panel derecho:** detalle del nodo o conexión seleccionados, datos del análisis y acciones contextuales.
- **Barra inferior:** estado de la sesión, cobertura, fallas y zoom.

Arrastrar un nodo solo cambia su posición visual; nunca modifica la topología ni los resultados de los algoritmos. Los cambios de fallas, nodos y conexiones existen solo durante la sesión: el programa no guarda el archivo de datos.

Atajos principales: `Ctrl+O` cargar, `Ctrl+N` nueva falla, `Ctrl+R` reparar, `Ctrl+A` análisis, `Ctrl+P` plan de reparación, `Ctrl+1`…`Ctrl+5` modos, `F1` ayuda, `Esc` quitar selección. Con el mapa enfocado: rueda para zoom, arrastrar el fondo para desplazar, doble clic para enfocar, `R` reorganizar, `0` ajustar y `+`/`−` zoom.

El botón **Plan** (o `Ctrl+P`) abre directamente el plan priorizado. La tabla muestra la posición, el componente, la afectación, el costo y los dispositivos restablecidos en el orden exacto de `PlanReparacion`; al elegir una fila, el nodo o la conexión se centra en el mapa.

## Estructura

```text
src/redes/
├── modelo/      Nodo, Arista, Grafo, Escenario, Red y enumeraciones
├── io/          CargadorRed
├── algoritmos/  Servicio, PlanReparacion, Vulnerabilidad, FlujoCapacidad
├── app/         Main, RedesApp, MapaRed y Reportes
└── ui/          Tema, controlador, componentes Swing, layout y vistas
```

`redes.ui.ControladorRed` coordina la carga y las operaciones en segundo plano con `SwingWorker`; `AnalisisRed` reúne los resultados de los algoritmos existentes sin duplicar sus fórmulas. `redes.ui.vista` contiene la ventana, el mapa, los paneles y los diálogos.

## Alcance

La aplicación es una herramienta académica de grafos con reglas simplificadas; no sustituye una simulación hidráulica o eléctrica de ingeniería. El plan de reparación es voraz y no garantiza el óptimo global; la vulnerabilidad analiza el diseño sin fallas; la capacidad solo incluye dispositivos conectados por el cálculo de servicio.

## Documentación

- [ayuda.md](ayuda.md): guía de uso, interfaz, atajos, algoritmos, formato de datos y preguntas frecuentes.
- [README del repositorio](../README.md): resumen general y estructura del proyecto.
