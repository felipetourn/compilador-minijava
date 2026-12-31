# Compilador de MiniJava

[![CI](https://github.com/felipetourn/compilador-minijava/actions/workflows/ci.yml/badge.svg)](https://github.com/felipetourn/compilador-minijava/actions/workflows/ci.yml)

Compilador de MiniJava, un subconjunto de Java, escrito en Scala 3. Traduce un archivo fuente a código ensamblador para CeIVM, una máquina virtual de pila, sin usar generadores de lexers ni de parsers.

Además del lenguaje base, soporta genéricos, lambdas, clases selladas y punto flotante. La gramática completa está en [docs/Gramatica_final.txt](docs/Gramatica_final.txt).

## Cómo usarlo

### Con Docker

Compila el programa y lo ejecuta:

```bash
docker build -t minijava .
docker run --rm -i -v "${PWD}:/work" minijava /work/programa.java
```

### Sin Docker

Requiere JDK 21 y [sbt](https://www.scala-sbt.org/).

```bash
sbt assembly
java -jar target/scala-3.3.6/Compilador.jar programa.java programa.asm
java -jar CeIVM-cei2011.jar programa.asm
```

| Opción | Efecto |
| --- | --- |
| `-l` | Solo análisis léxico: imprime los tokens |
| `-ast` | Imprime el árbol sintáctico |

Sin archivo de salida, solo verifica que el programa sea válido.

## Arquitectura

```mermaid
flowchart LR
    A[Fuente] --> B[Lexer]
    B --> C[Parser]
    C --> D[Tabla de símbolos y AST]
    D --> E[Análisis semántico]
    E --> F[Generación de instrucciones]
    F --> G[Optimización]
    G --> H[Ensamblador CeIVM]
```

| Paquete | Responsabilidad |
| --- | --- |
| `sourcemanager` | Lectura del archivo fuente |
| `compiler.lexer` | Tokens y errores léxicos |
| `compiler.parser` | Parser descendente recursivo y recuperación de errores |
| `compiler.entity.ast` | Nodos del AST: cada uno se verifica y genera su código |
| `compiler.entity.symbolTable` | Clases, interfaces, métodos, atributos y tipos |
| `compiler.semantic` | Tabla de símbolos y coordinación de los chequeos |
| `compiler.generation` | Instrucciones, rutinas de soporte y optimizaciones |

Diagramas: [tabla de símbolos](docs/DiagramaDeClases.png), [AST](docs/DiagramaDeClasesAST.png) y [traits del AST](docs/DiagramaDeTraitsAST.png).

## Decisiones de diseño

**Instrucciones como datos.** La generación produce una lista de instrucciones y recién al final la convierte en texto. Eso permite optimizar sobre una estructura tipada. A cambio, el programa generado completo queda en memoria.

**Emitir solo lo alcanzable.** Las rutinas de soporte y los métodos que no se alcanzan desde el arranque no llegan a la salida. Obliga a que cada instrucción que use una etiqueta la declare como referencia.

**Punto flotante por software.** Suma, producto, división, resto y comparación son rutinas en ensamblador sobre la representación IEEE 754. Es más lento que usar enteros de punto fijo, pero conserva el comportamiento esperado de `float`.

**Tabla de símbolos global.** Simplifica la firma de los chequeos de cada nodo. A cambio, hay que reiniciarla en cada compilación y no se pueden compilar dos programas en paralelo en el mismo proceso.

## Tests

```bash
sbt test
```

La suite tiene 1.291 programas en `resources/`, separados en correctos y con errores para cada etapa. Los de generación se compilan, se ejecutan en CeIVM y se compara su salida. En cada push, GitHub Actions corre la suite y prueba la imagen de Docker.

## Limitaciones

- No hay recolección de basura: la memoria reservada no se libera.
- `double` usa la misma representación que `float`, así que no agrega precisión.
