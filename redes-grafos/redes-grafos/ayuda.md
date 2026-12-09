# Guía de NEXO: gestión de redes de servicio con grafos

NEXO convierte el proyecto académico `redes-grafos` en una aplicación de escritorio para explorar una red de servicios, registrar fallas, repararlas y consultar los resultados de sus algoritmos. El modelo, la carga de archivos, los cálculos y el menú de consola original se conservan; la interfaz gráfica es el modo de inicio predeterminado.

La aplicación está escrita en **Java 21** con **Swing y Graphics2D**, sin Maven, Gradle ni librerías externas.

---

## 1. ¿Qué hace el programa?

Representa una red de servicio —por ejemplo, agua o electricidad— como un grafo:

- Los **nodos** son fuentes, puntos de distribución, subestaciones y dispositivos consumidores.
- Las **aristas** son conexiones no dirigidas con capacidad y longitud.
- Un **escenario** independiente guarda qué nodos y conexiones están averiados.

Con los archivos de ejemplo, `datos/red_agua.txt` y `datos/red_electrica.txt`, la aplicación puede:

- Mostrar la topología y el estado de la red.
- Calcular qué dispositivos reciben servicio y con qué presión o tensión residual.
- Identificar dispositivos afectados por las fallas actuales.
- Proponer un orden de reparación según los dispositivos que cada reparación restablece.
- Detectar puentes y puntos de articulación, y medir su impacto real.
- Estimar cuánto flujo o potencia entrega la red respetando capacidades y demandas.

Es una **herramienta académica de grafos** con reglas simplificadas. No sustituye un modelo hidráulico o eléctrico de ingeniería.

---

## 2. Requisitos y compilación

Necesitas un **JDK 21**:

```text
java --version
javac --version
```

Ejecuta los comandos desde la carpeta que contiene `src`, `datos` y `README.md` (normalmente `redes-grafos/redes-grafos`).

### Windows (PowerShell)

```powershell
New-Item -ItemType Directory -Force .\out | Out-Null
$archivosJava = Get-ChildItem .\src -Recurse -Filter *.java | ForEach-Object { $_.FullName }
javac -encoding UTF-8 -d .\out $archivosJava
```

### macOS o Linux (Bash)

```bash
mkdir -p out
javac -encoding UTF-8 -d out $(find src -name '*.java')
```

La carpeta `out` contiene las clases compiladas. Si la borras, vuelve a compilar antes de ejecutar.

---

## 3. Formas de ejecución

| Comando | Resultado |
|---|---|
| `java -cp out redes.app.Main` | Interfaz gráfica con `datos/red_agua.txt` si existe. |
| `java -cp out redes.app.Main datos/red_electrica.txt` | Interfaz gráfica con la red eléctrica de ejemplo. |
| `java -cp out redes.app.Main ruta/red.txt` | Interfaz gráfica con otro archivo de red. |
| `java -cp out redes.app.Main --consola` | Menú interactivo original en la terminal. |
| `java -cp out redes.app.Main --demo` | Imprime el mapa y todos los reportes, y termina. |
| `java -cp out redes.app.Main --ayuda` | Muestra el uso y las opciones disponibles. |

También se acepta `--gui` para forzar la interfaz gráfica. Si el sistema no tiene un entorno gráfico disponible, `Main` avisa y cae automáticamente al menú de consola.

La ruta del archivo se resuelve desde la carpeta actual de la terminal. Sin archivo, el programa busca `datos/red_agua.txt` y algunas rutas alternativas del repositorio.

### Desde un IDE

1. Configura un JDK 21.
2. Usa `src` como carpeta de fuentes y ejecuta `redes.app.Main`.
3. Deja el directorio de trabajo en la raíz del proyecto (`redes-grafos/redes-grafos`), donde está `datos/red_agua.txt`.
4. Para abrir la consola, añade `--consola` a los argumentos del programa.

---

## 4. La interfaz gráfica

### 4.1 Distribución de la ventana

- **Cabecera:** marca NEXO, red activa, estado global (`OPERATIVA`, `DEGRADADA` o `SERVICIO CRÍTICO`), menú **Red**, botones **Nueva falla**, **Reparar**, **Análisis**, **Plan**, ayuda y ajustes.
- **Panel izquierdo:** fuentes, consumidores, conexiones, dispositivos afectados, cobertura del servicio y fallas activas.
- **Mapa central:** el grafo real con zoom, desplazamiento, selección, tooltips y la leyenda del modo activo.
- **Panel derecho:** detalle contextual del nodo o conexión seleccionados, datos del análisis y acciones.
- **Barra inferior:** estado de la última operación, cobertura, fallas y zoom actual.

La ventana adapta su tamaño al área útil de la pantalla y tiene un tamaño mínimo de 1100 × 640 píxeles.

### 4.2 Modos del mapa

La barra superior del mapa permite cambiar entre cinco vistas:

| Modo | Qué muestra |
|---|---|
| **General** | Topología, tipos de nodo y estado de las conexiones. |
| **Servicio** | Cobertura: nodos con o sin servicio y presión/tensión residual. |
| **Fallas** | Componentes fuera de servicio y dispositivos afectados por el escenario actual. |
| **Flujo** | Cobertura de capacidad por dispositivo: total, parcial o sin entrega. |
| **Vulnerabilidad** | Puentes y puntos de articulación detectados por Tarjan, sin fallas. |

La leyenda inferior explica los colores de cada modo. Los valores de presión o flujo aparecen al pasar el cursor por un dispositivo o al seleccionarlo; los tooltips muestran los datos completos del nodo o la conexión.

### 4.3 Cómo interactuar con el mapa

- **Clic:** seleccionar un nodo o una conexión.
- **Rueda:** acercar o alejar el mapa.
- **Arrastrar el fondo:** desplazar la vista.
- **Arrastrar un nodo:** cambiar solo su posición visual. La topología, las fallas y los algoritmos **no** se modifican.
- **Doble clic en un nodo:** enfocarlo y seleccionarlo.
- **Hover:** ver tooltip y valores de servicio o flujo.
- **Esc:** quitar la selección.

El mapa se ajusta automáticamente al cargar una red. Los controles de la esquina derecha permiten acercar, alejar, ajustar la vista y reorganizar la disposición.

### 4.4 Operaciones

**Menú Red**

- **Cargar red…:** abre un selector con los archivos `.txt` encontrados en las carpetas `datos` del proyecto, o permite escribir una ruta manualmente. El botón **Examinar…** abre un navegador oscuro propio que solo muestra carpetas y archivos `.txt`.
- **Agregar nodo…:** formulario con ID, nombre, tipo, capacidad, consumo y carga inicial.
- **Agregar conexión…:** formulario con ID, nodos origen y destino, capacidad y longitud.
- **Limpiar todas las fallas:** repara todo el escenario actual.

**Nueva falla**

Permite registrar la falla de un nodo o de una conexión. También puedes hacerlo desde el panel de detalle del elemento seleccionado.

**Reparar**

Se activa cuando hay fallas pendientes. Permite elegir un nodo o una conexión averiada y repararla.

**Plan de reparación**

El botón **Plan** de la cabecera, el acceso **Plan de reparación** del panel lateral y `Ctrl+P` abren directamente la pestaña del plan. La tabla conserva el orden real de `PlanReparacion` y muestra posición, componente, categoría (`Nodo`/`Conexión`), afectación (dispositivos restablecidos), costo y los IDs restablecidos. El filtro segmentado **Todos / Nodos / Conexiones** solo oculta filas: no reordena ni renumera, y la columna `#` mantiene el orden global. Junto al criterio se muestra el desglose del plan completo, por ejemplo `3 conexiones · 1 nodo`. Al seleccionar una fila, la ventana se cierra y el nodo o la conexión se centra en el mapa.

**Análisis**

Abre un centro con cinco pestañas: **Servicio**, **Afectados**, **Plan de reparación**, **Vulnerabilidad** y **Capacidad**. Al seleccionar una fila de una tabla, la ventana se cierra y el elemento correspondiente queda seleccionado en el mapa.

**Ajustes**

Muestra los parámetros de la red y permite activar o desactivar las animaciones y las etiquetas de los nodos. También permite reorganizar el mapa.

### 4.5 Atajos de teclado

| Atajo | Acción |
|---|---|
| `Ctrl+O` | Cargar red. |
| `Ctrl+N` | Registrar una falla. |
| `Ctrl+R` | Reparar un componente. |
| `Ctrl+A` | Abrir el centro de análisis. |
| `Ctrl+P` | Abrir el plan de reparación priorizado. |
| `Ctrl+1` | Vista General. |
| `Ctrl+2` | Vista Servicio. |
| `Ctrl+3` | Vista Fallas. |
| `Ctrl+4` | Vista Flujo. |
| `Ctrl+5` | Vista Vulnerabilidad. |
| `F1` | Centro de ayuda. |
| `Esc` | Quitar la selección actual. |

Con el mapa enfocado:

| Atajo | Acción |
|---|---|
| `R` | Reorganizar la disposición. |
| `0` | Ajustar la vista a la ventana. |
| `+` o `=` | Acercar. |
| `−` | Alejar. |
| `Esc` | Quitar la selección. |

---

## 5. Menú de consola original

El menú se abre con `--consola` o automáticamente si no hay entorno gráfico. Primero se muestra el mapa topológico y después el menú:

| Opción | Acción |
|---:|---|
| 1 | Mostrar resumen, parámetros y fallas actuales. |
| 2 | Agregar un nodo (`FUENTE`, `DISTRIBUCION`, `SUBESTACION`, `DISPOSITIVO`). |
| 3 | Agregar una arista entre dos nodos existentes. |
| 4 | Registrar la falla de un nodo. |
| 5 | Registrar la falla de una arista. |
| 6 | Reparar un nodo o una arista usando su ID. |
| 7 | Mostrar los dispositivos afectados. |
| 8 | Mostrar el plan priorizado de reparación. |
| 9 | Mostrar el análisis de vulnerabilidad. |
| 10 | Simular la capacidad con las fallas actuales. |
| 11 | Volver a mostrar el mapa. |
| 0 | Salir. |

`--demo` ejecuta el mapa y los reportes de las opciones 1, 7, 8, 9 y 10 sin abrir el menú.

---

## 6. Cómo funcionan los algoritmos

### 6.1 Servicio: Dijkstra multi-fuente con máxima presión

`Servicio.calcular` parte de todas las fuentes operativas y explora el grafo con una cola de prioridad. A diferencia de un Dijkstra de distancia mínima, busca **maximizar la carga residual**.

Al avanzar por una arista:

1. Comprueba que la arista y el siguiente nodo estén operativos.
2. Descarta aristas cuya longitud supere `distanciaMaxima`.
3. Resta la pérdida `decaimientoPorUnidad × longitud`.
4. Descarta el camino si la carga queda por debajo de `presionMinima`.

Los dispositivos son terminales: reciben servicio, pero no reenvían el recurso. Este cálculo decide conectividad y presión; **no distribuye caudal según las capacidades**.

### 6.2 Plan de reparación: heurística voraz

Para cada falla pendiente, el algoritmo simula cuántos dispositivos nuevos recuperarían servicio si se reparara solo ese componente. Elige el que más dispositivos restablece; en caso de empate, prioriza el menor costo y luego el ID. La interfaz muestra ese mismo orden y criterio, sin recalcular ni alterar la heurística.

- Costo de reparar una arista: su longitud.
- Costo de reparar un nodo: `50`.
- Después de cada reparación simulada vuelve a calcular las prioridades.

Es una heurística: ofrece una prioridad razonable, pero **no garantiza el plan globalmente óptimo**. Los costos son valores de comparación del programa, no precios monetarios.

### 6.3 Vulnerabilidad: Tarjan

Busca:

- **Puentes:** aristas cuya eliminación separa partes del grafo.
- **Puntos de articulación:** nodos intermedios cuya eliminación separa partes del grafo.

Después simula la falla de cada hallazgo y calcula cuántos dispositivos que normalmente reciben servicio lo perderían. Así distingue una conexión estructuralmente importante de una que realmente deja usuarios sin servicio. El análisis estudia el **diseño sin las fallas registradas** e ignora las aristas más largas que la distancia máxima. Los hallazgos se ordenan por cantidad de dispositivos aislados.

### 6.4 Capacidad: flujo máximo Edmonds–Karp

Construye una red de flujo y busca caminos aumentantes con BFS. Respeta:

- La capacidad de cada conexión.
- Los límites de capacidad de los nodos intermedios.
- La demanda de cada dispositivo.

El resultado estima lo entregado y el déficit por dispositivo. Se usa el escenario de fallas actual y solo se incluyen los dispositivos que `Servicio` encuentra conectados.

Un dispositivo puede tener ruta y presión suficientes y, aun así, recibir menos de su demanda por un cuello de botella de capacidad.

---

## 7. Formato del archivo de datos

El archivo usa una instrucción por línea. Las líneas vacías se ignoran y `#` inicia un comentario. El orden básico es: declarar la red, sus parámetros, todos los nodos, sus aristas y, opcionalmente, las fallas iniciales.

```text
RED nombre AGUA
PARAMETROS distanciaMaxima presionMinima decaimientoPorUnidad
NODO id TIPO capacidad consumo cargaInicial nombre opcional
ARISTA id origen destino capacidad longitud
FALLA_NODO id
FALLA_ARISTA id
```

Ejemplo mínimo:

```text
RED MiRed AGUA
PARAMETROS 250 20 0.2
NODO F1 FUENTE 100 0 100 Fuente principal
NODO C1 DISTRIBUCION 80 0 0 Caja central
NODO D1 DISPOSITIVO 0 10 0 Escuela
ARISTA a1 F1 C1 50 100
ARISTA a2 C1 D1 20 30
FALLA_ARISTA a2
```

Notas:

- `AGUA` muestra flujo en `L/s` y carga en `m.c.a.`; `ELECTRICA` muestra `kW` y `V`.
- Los valores numéricos deben ser finitos; `distanciaMaxima` también admite `Infinity`.
- Los tipos de nodo se escriben como `FUENTE`, `DISTRIBUCION`, `SUBESTACION` o `DISPOSITIVO`.
- Declara los nodos antes de las aristas que los referencian.
- Capacidad `0` significa “sin límite” en los cálculos de flujo.
- `consumo` es la demanda de un dispositivo; en otros nodos normalmente es `0`.
- `cargaInicial` es la presión o tensión inicial de una fuente.
- La distancia máxima se aplica a cada arista; la pérdida de carga se acumula a lo largo de la ruta.
- Si se omite el nombre de un nodo, se usa su ID. Los nombres pueden contener espacios.
- Los IDs de nodos y aristas deben ser únicos dentro de su grupo.

### 7.1 Red eléctrica de ejemplo

`datos/red_electrica.txt` es una red `ELECTRICA` con 2 fuentes, 6 subestaciones, 8 dispositivos y 16 conexiones. Usa longitud en metros, potencia en kW y tensión en V. Sus parámetros son `PARAMETROS 300 180 0.05`: distancia máxima de 300 m, tensión mínima de 180 V y caída de 0.05 V por metro.

La topología combina un anillo `S3–S4–S5–S3` (conexiones L5, L6 y L7), una rama radial `S2–S6–D6/D7` y acometidas como `S1–D8`. El escenario inicial incluye:

- `FALLA_ARISTA L5`: corta la Subestación Oeste (D1 y D2).
- `FALLA_ARISTA L7`: vía alterna Oeste–Este; es redundante cuando L5 se repara.
- `FALLA_ARISTA L14`: deja sin servicio el Bombeo D6.
- `FALLA_NODO D3`: avería la Escuela.

Con ese escenario, el plan priorizado conserva el orden global **L5 → L14 → D3 → L7**. Para abrir la red:

```text
java -cp out redes.app.Main datos/red_electrica.txt
```

---

## 8. Estructura y arquitectura

```text
redes-grafos/
├── README.md
├── ayuda.md
├── datos/
│   ├── red_agua.txt
│   └── red_electrica.txt
└── src/
    └── redes/
        ├── algoritmos/
        ├── app/
        ├── io/
        ├── modelo/
        └── ui/
```

| Paquete / clase | Responsabilidad |
|---|---|
| `redes.modelo.Nodo`, `Arista` | Vértices y aristas inmutables (records). |
| `redes.modelo.Grafo` | Lista de adyacencia no dirigida; admite aristas paralelas. |
| `redes.modelo.Escenario` | Conjunto inmutable de fallas para simular escenarios. |
| `redes.modelo.Red` | Grafo, parámetros físicos, unidades y escenario vigente. |
| `redes.io.CargadorRed` | Lee el archivo de texto y construye la red. |
| `redes.algoritmos.Servicio` | Conectividad y presión/tensión residual. |
| `redes.algoritmos.PlanReparacion` | Prioridad voraz de reparaciones. |
| `redes.algoritmos.Vulnerabilidad` | Puentes, puntos de articulación e impacto. |
| `redes.algoritmos.FlujoCapacidad` | Flujo máximo con capacidades y demandas. |
| `redes.app.Main`, `RedesApp` | Entrada, selección de modo y arranque de Swing. |
| `redes.app.MapaRed`, `Reportes` | Mapa y reportes de la consola original. |
| `redes.ui.Tema` | Paleta, tipografías y utilidades visuales. |
| `redes.ui.ControladorRed` | Coordinación de carga, mutaciones y análisis con `SwingWorker`. |
| `redes.ui.AnalisisRed` | Orquestación de los algoritmos existentes. |
| `redes.ui.vista` | Ventana principal, mapa, paneles y diálogos. |

La interfaz no duplica fórmulas: `AnalisisRed` llama a `Servicio`, `PlanReparacion`, `Vulnerabilidad` y `FlujoCapacidad`. La carga y las operaciones pesadas se ejecutan fuera del hilo de eventos de Swing y la vista se actualiza en el EDT.

El mapa mantiene posiciones visuales independientes del modelo. Arrastrar un nodo no altera el grafo ni los resultados.

---

## 9. Persistencia, alcance y errores

- **No hay persistencia.** Al cerrar la sesión se pierden las fallas, nodos y conexiones agregados. Para conservar una red, edita su archivo `.txt` y vuelve a cargarlo.
- El programa no modifica automáticamente los archivos de `datos/`.
- Los costos de reparación y las unidades son valores de comparación académicos.
- El plan de reparación es voraz y no garantiza el óptimo global.
- La vulnerabilidad analiza el diseño sin fallas.
- La capacidad solo incluye dispositivos conectados por `Servicio`.

Si el archivo tiene un error, el mensaje suele indicar la línea. Revisa instrucciones desconocidas, valores numéricos inválidos, tipos mal escritos o aristas que referencian nodos aún no declarados.

---

## 10. Preguntas frecuentes

### ¿Por qué un dispositivo aparece afectado?

Puede estar averiado, no tener una ruta operativa desde ninguna fuente, estar detrás de una arista demasiado larga o recibir una presión/tensión calculada por debajo del mínimo configurado.

### ¿Por qué la capacidad muestra déficit aunque haya servicio?

Porque “tener servicio” significa que existe una ruta válida con carga suficiente. El cálculo de capacidad agrega límites de flujo de aristas y nodos, además de la demanda; un cuello de botella puede reducir lo entregado.

### ¿Una falla cambia permanentemente el grafo?

No. El grafo conserva su topología y las fallas se registran en un `Escenario` aparte. Puedes registrar o reparar fallas durante la sesión, pero no se guardan al salir.

### ¿Mover un nodo en el mapa cambia la simulación?

No. El arrastre solo modifica la posición visual. La topología, las longitudes, las capacidades y las fallas permanecen intactas.

### ¿El plan de reparación siempre encuentra la mejor solución?

No necesariamente. Prioriza el mayor beneficio inmediato y recalcula después de cada paso. Es útil para ordenar reparaciones, pero no asegura el óptimo global.

### ¿Puedo crear mi propia red?

Sí. Copia `datos/red_agua.txt` o `datos/red_electrica.txt`, modifica los nodos, conexiones, parámetros y fallas, y pasa la ruta nueva al programa:

```text
java -cp out redes.app.Main datos/mi_red.txt
```

También puedes cargarla desde la interfaz con **Red → Cargar red…**.

### ¿Necesito instalar Maven o Gradle?

No. Basta con un JDK y los comandos `javac` y `java`.

### ¿La aplicación no abre una ventana?

Comprueba que estás en un entorno con escritorio. Si Java detecta modo headless, la aplicación cae automáticamente al menú de consola; también puedes usar `--consola` de forma explícita.
