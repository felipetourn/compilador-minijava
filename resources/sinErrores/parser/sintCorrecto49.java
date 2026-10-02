///[SinErrores]
// Modificadores final, sealed, non-sealed y permits en todas sus formas. sealed, permits y non
// siguen siendo identificadores validos, y non-sealed sigue siendo una resta dentro de una expresion

sealed class Figura permits Circulo, Cuadrado {
}

final class Circulo extends Figura {
    public final void m() { }
    public static final int s() { }
    private final static <T> T g(T x) { }
    final <T> void h(T x) { }
    static <T> T k(T x) { }
}

non-sealed class Cuadrado extends Figura {
}

sealed interface Forma permits Punto {
}

final class Punto implements Forma {
}

sealed interface SinLista {
}

non-sealed interface Abierta extends SinLista {
}

class Usos {
    int sealed;
    int permits;
    int non;
    void permits(int sealed) {
        var resta = non-sealed;
        var otra = non - sealed;
        int x = non-sealed-permits;
    }
}
