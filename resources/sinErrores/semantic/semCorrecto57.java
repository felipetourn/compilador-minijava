///[SinErrores]
// Clases y metodos final: un metodo final puede ser estatico, generico o privado, una clase final
// puede heredar e implementar, y un metodo privado final no se hereda, por lo que puede redeclararse

class Beta {
}

interface Servicio {
    void servir();
}

final class Hoja implements Servicio {
    final void m() { }
    static final int s() { return 0; }
    final static <T> T g(T x) { return null; }
    public final void servir() { }
    private final void q() { }
}

class Base {
    final void m() { }
    private final void q() { }
    void r() { }
    static final void s() { }
}

class Derivada extends Base {
    void q() { }
    final void r() { }
    static void t() { }
}

final class Nieta extends Derivada {
}

class Caja<T> {
    final T dar(T x) { return null; }
}

final class CajaBeta extends Caja<Beta> {
}
