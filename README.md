# 🛵 Domi · El reto de los domicilios

Aplicación de consola en **Java puro** que gestiona clientes, repartidores y pedidos de Domi y que decide sola qué repartidor le conviene a cada pedido.

> **Hackathon Java · Generation Colombia · Cohorte 15**

## 1. Equipo

| | |
|---|---|
| **Nombre del equipo** | _(completar)_ |
| **Integrantes y rol** | _(completar: nombre · rol)_ |
| **Video demo (máx. 3 min)** | _(completar: enlace a YouTube oculto o Google Drive)_ |

Roles sugeridos: 🏗️ Arquitecto/a del modelo · ⚙️ Responsable de reglas · 🖥️ Responsable de la terminal · 🧪 QA · 🔀 Integrador/a Git.

## 2. Cómo ejecutar el proyecto en IntelliJ IDEA

Requisitos: **JDK 17 o superior** (se desarrolló y probó con JDK 21). No usa Maven ni frameworks.

1. `File → New → Project…` → _Java_ → _Build system: IntelliJ_ → elija el JDK 17+.
2. Copie la carpeta `domi/src` de este repositorio dentro del proyecto (o clone el repo y use `File → Open`).
3. Si `src` no aparece en azul: clic derecho sobre `src` → `Mark Directory as → Sources Root`.
4. Ejecute `domi/src/app/Main.java` (clic derecho → `Run 'Main.main()'`).
5. Para correr los **casos de aceptación** de la sección 11 del reto: ejecute `domi/src/pruebas/PruebasAceptacion.java`. Debe mostrar todo en ✅.

Desde la terminal (opcional):

```bash
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out app.Main                 # la aplicación
java -cp out pruebas.PruebasAceptacion # los casos de prueba
```

## 3. Arquitectura

Tres paquetes, cada uno con una única responsabilidad y con dependencias en un solo sentido: `app → servicio → modelo`.

```
src/
├── modelo/      Representa el negocio. Cada clase se valida a sí misma.
├── servicio/    Reglas del negocio. No lee del teclado ni imprime.
├── app/         Terminal: menú, lectura de datos, mensajes y manejo de errores.
└── pruebas/     Casos de aceptación (Java puro, sin frameworks).
```

> **Main pregunta y muestra. El servicio decide. El modelo se valida a sí mismo.**

| Paquete | Clase | Responsabilidad |
|---|---|---|
| `modelo` | `Cliente` | Datos del cliente; los setters validan y lanzan `IllegalArgumentException`. La cédula no tiene setter. |
| | `Repartidor` (abstracta) | Código, nombre, disponibilidad y calificaciones. Declara `calcularCosto`, `calcularTiempo` y `puedeLlevar`. |
| | `Bici`, `Moto`, `Carro`, `Dron` | Cada una implementa su fila de la tabla de tarifas. |
| | `TipoRepartidor` (enum) | Catálogo y “fábrica” de tipos. Único lugar donde se registra un tipo nuevo. |
| | `Calificable` (interfaz) | `calificar(int)` y `obtenerPromedio()`. |
| | `Pedido` | Número, cliente, repartidor, costo, tiempo y estado. Solo permite transiciones válidas. |
| | `EstadoPedido` (enum) | `EN_CAMINO`, `ENTREGADO`, `CANCELADO` y sus transiciones. |
| `servicio` | `DomiService` | Colecciones y reglas: cotizar, asignar, entregar, cancelar, lluvia y cierre del día. |
| | `CoberturaBarrios` | Barrios con cobertura y su distancia al local. |
| | `EstrategiaAsignacion` / `MenorCostoLuegoTiempo` | Regla 5.3 aislada detrás de una interfaz. |
| | `Cotizacion`, `ResultadoPedido`, `ReporteCierre` | Objetos de resultado (`record`) que el servicio devuelve a la terminal. |
| `app` | `Main` | Arma las piezas y arranca. |
| | `MenuOperador` | Opciones 0–13, cada una dentro de un `try/catch`. |
| | `Consola`, `Formato` | Entrada/salida y formato colombiano (`$4.400`, `7,2 min`). |

### Diagrama de clases

```mermaid
classDiagram
    direction LR
    class Calificable {
        <<interface>>
        +calificar(int)
        +obtenerPromedio() double
    }
    class Repartidor {
        <<abstract>>
        -codigo
        -nombre
        -disponible
        +calcularCosto(km)* long
        +calcularTiempo(km)* double
        +puedeLlevar(km, grande)* boolean
        +soportaLluvia() boolean
        +getTipo()* TipoRepartidor
    }
    class Bici
    class Moto
    class Carro
    class Dron
    class TipoRepartidor {
        <<enum>>
        BICI MOTO CARRO DRON
        +crear(codigo, nombre) Repartidor
    }
    class Cliente
    class Pedido {
        -estado EstadoPedido
        +entregar()
        +cancelar()
    }
    class EstadoPedido {
        <<enum>>
        EN_CAMINO ENTREGADO CANCELADO
    }
    class DomiService {
        -modoLluvia
        +crearPedido() ResultadoPedido
        +entregarPedido()
        +cancelarPedido()
        +generarCierreDelDia() ReporteCierre
    }
    class EstrategiaAsignacion {
        <<interface>>
    }
    class MenorCostoLuegoTiempo
    class CoberturaBarrios
    class MenuOperador

    Calificable <|.. Repartidor
    Repartidor <|-- Bici
    Repartidor <|-- Moto
    Repartidor <|-- Carro
    Repartidor <|-- Dron
    TipoRepartidor ..> Repartidor : crea
    Pedido --> Cliente
    Pedido --> Repartidor
    Pedido --> EstadoPedido
    DomiService --> Pedido
    DomiService --> Cliente
    DomiService --> Repartidor
    DomiService --> CoberturaBarrios
    DomiService --> EstrategiaAsignacion
    EstrategiaAsignacion <|.. MenorCostoLuegoTiempo
    MenuOperador --> DomiService
```

### Buenas prácticas aplicadas

- **Encapsulamiento:** atributos privados; los setters validan y el objeto nunca queda en un estado inválido.
- **Polimorfismo real:** el servicio nunca pregunta “¿de qué tipo eres?”. Le pregunta a cada repartidor cuánto cobra y cuánto demora.
- **Abierto/cerrado:** la regla de asignación vive detrás de `EstrategiaAsignacion`; los tipos de repartidor, en `TipoRepartidor`. Se extiende sin modificar lo que ya funciona.
- **Una sola responsabilidad:** `Consola` lee/escribe, `Formato` da formato, `MenuOperador` orquesta, `DomiService` decide.
- **Sin código repetido:** las fórmulas de costo y tiempo están una sola vez en `Repartidor` (`costoLineal`, `minutosPara`) y las validaciones comunes en `Validaciones`.
- **Operaciones atómicas:** editar un cliente o entregar un pedido valida todo *antes* de cambiar nada (si la calificación es inválida, el pedido sigue `EN_CAMINO`).
- **Aritmética entera para el dinero:** el recargo de lluvia se calcula con `long`, no con decimales, para evitar errores de redondeo.
- **La app nunca se cae:** cada opción está dentro de un `try/catch`; además se controla el cierre inesperado de la entrada.
- **Extras:** `enum` para estados y tipos de repartidor; barrios aceptados sin importar mayúsculas ni tildes (`usaquen` → `Usaquén`); no se puede cambiar la disponibilidad de un repartidor que está en un domicilio.

## 4. Respuestas a las preguntas del reto

### Sección 6.3 · Estructuras de datos

| Pregunta | Respuesta |
|---|---|
| ¿Por qué un **mapa** y no una lista para los clientes? | Siempre buscamos al cliente por su cédula. Con un `HashMap` la búsqueda es directa por llave (no hay que recorrer todos los clientes) y la llave es única, así que una cédula repetida es imposible por construcción. |
| ¿Qué ventaja tiene que los barrios en un `HashSet` **no se repitan**? | Un barrio es o no es parte de la cobertura; tenerlo dos veces no aporta nada y podría generar inconsistencias. El `HashSet` lo garantiza solo y `contains` responde rápido. |
| ¿Por qué el operador **nunca escribe los km**? | Los km son un dato del negocio, no de la conversación: si el operador los escribiera podría equivocarse o dar valores distintos para el mismo barrio. Con el mapa barrio → km hay una única fuente de verdad y el operador solo indica el barrio del cliente. |
| ¿Por qué en **repartidores** sí sirve una lista? | Hay pocos, se registran en orden y para cotizar siempre hay que recorrerlos todos, así que no necesitamos acceso por llave. El orden de registro se conserva al listarlos. |
| ¿Cómo encuentran un **pedido por su número**? | Recorriendo la lista y comparando `getNumero()`. Como los números son consecutivos se podría usar `get(numero - 1)`, pero eso acopla la búsqueda a un detalle de cómo se numera; preferimos la búsqueda explícita (con muchos pedidos, el siguiente paso sería un `HashMap`). |

### Preguntas del equipo durante los niveles

- **¿Por qué nadie puede crear “un repartidor” a secas?** Porque no sabe cobrar ni a qué velocidad va: eso depende del tipo. Hacer `Repartidor` abstracta lo impide y obliga a cada hija a definir su comportamiento.
- **¿Por qué la cédula no se edita?** Es la identidad del cliente y la llave del mapa; cambiarla dejaría el mapa y los pedidos apuntando a una cédula que ya no existe.
- **¿Por qué `calcularCosto`, `calcularTiempo` y `puedeLlevar` no se escriben en `Repartidor`?** Porque cada tipo tiene tarifas, velocidad y límites distintos; `Repartidor` no puede saber cuáles. Las declara como contrato y cada hija responde con su propia fila de la tabla.
- **¿Qué pasa con `Bici`, `Moto` y `Carro` cuando `Repartidor` implementa `Calificable`?** Heredan `calificar` y `obtenerPromedio` sin escribirlos otra vez, y también cualquier tipo futuro, como el dron.
- **¿Lista de calificaciones o suma + cantidad?** Elegimos **suma y cantidad**: solo necesitamos el promedio, no el historial; ocupa memoria constante y calcular el promedio es una división. Si Domi quisiera ver cada calificación, habría que guardar la lista.

### Dónde quedó la regla de la lluvia y por qué

La regla se reparte según **quién tiene la información para decidir**:

- **`DomiService`** guarda el estado global (`modoLluvia`), decide qué repartidores pueden trabajar mientras llueve y aplica el **recargo del 20 %**. Es una decisión de operación y de precios del negocio, y el servicio es quien coordina la cotización.
- **Cada `Repartidor`** responde a una sola pregunta sobre sí mismo: `soportaLluvia()`. `Bici` y `Dron` responden `false`; el resto usa el valor por defecto `true`.
- **`Main`/`MenuOperador`** solo muestra el aviso “MODO LLUVIA ACTIVO” consultando al servicio.

Así, el servicio no necesita saber *qué tipos* se mojan: solo pregunta. Un tipo nuevo declara si soporta lluvia y el resto del sistema no cambia.

### 🐉 Jefe final · ¿cuántos archivos tuvieron que tocar para agregar el dron?

**Dos:**

1. `modelo/Dron.java` — archivo **nuevo** con las tarifas, la velocidad, el alcance de 8 km y `soportaLluvia() = false`.
2. `modelo/TipoRepartidor.java` — **una línea**: `DRON("Dron", Dron::new)`.

No se modificó `DomiService` (cotización y asignación), ni `MenuOperador`, ni `Main`, ni `ReporteCierre`. Funciona porque (a) el servicio solo le pregunta a cada repartidor, (b) el menú de “registrar repartidor” se construye con `TipoRepartidor.values()` y (c) el cierre del día agrupa por `TipoRepartidor`, por lo que el dron aparece solo. Los casos 11 y 12 de la sección 11 lo comprueban.

## 5. Casos de prueba

`pruebas/PruebasAceptacion.java` automatiza los **12 casos de la sección 11** (cada uno parte de los datos de arranque) y 4 pruebas adicionales: calificaciones 0 y 6, no eliminar un cliente con pedido en camino, pedido sin repartidores disponibles y cuadre del cierre del día.

```
Resultado: 16 correctas, 0 fallidas.
```

## 6. 🤔 Reflexión de cierre

**Cierren el programa y vuelvan a abrirlo. ¿Qué pasó con los pedidos del día?**
Desaparecieron. Todo vive en las colecciones en memoria (`ArrayList` y `HashMap`), que existen solo mientras el programa está en ejecución. Al cerrarlo, se pierden clientes nuevos, pedidos, calificaciones y el cierre del día; al abrirlo, solo vuelven los datos de arranque.

**Si Domi abre una segunda sede con otro operador, ¿cómo compartirían los clientes y los pedidos entre las dos?**
Cada sede tendría su propia copia en memoria, así que no se ven entre sí. La solución es sacar los datos del programa y ponerlos en un lugar común: una **base de datos** compartida a la que ambas sedes se conecten (directamente o a través de un servicio). Además habría que resolver: que el número de pedido sea único entre sedes (lo asigna la base de datos), que dos operadores no asignen al mismo repartidor a la vez (transacciones) y que cada sede vea el estado actualizado de los repartidores. En el código, el paso natural es que `DomiService` deje de usar las listas directamente y dependa de **interfaces de repositorio** (`ClienteRepositorio`, `PedidoRepositorio`…) con una implementación en memoria y otra con base de datos. La arquitectura en capas ya prepara ese cambio.

_Respuesta guardada para retomarla en la próxima clase de bases de datos._

## 7. Git en equipo (recordatorio)

- Una rama por tarea (`nivel1-clientes`, `nivel2-cotizacion`, …) y Pull Request hacia `main`.
- `Main.java` y `MenuOperador.java` con un solo dueño para evitar conflictos.
- Commits pequeños con mensajes que digan qué cambió. Todos los integrantes deben tener commits.
