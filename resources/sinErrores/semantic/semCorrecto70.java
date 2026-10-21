///[SinErrores]
// Modificadores: un metodo final admite cualquier combinacion con static, genericidad y
// visibilidad, y un private final no se hereda

interface Servicio {
    void servir();
}

class Hoja implements Servicio {
    final void m() { }
    static final void s() { }
    final static <T> T g(T x) { return null; }
    private final void p() { }
    public final void servir() { }
}

final class Rama extends Hoja {
}

class Base {
    final void a() { }
    private final void b() { }
    void c() { }
}

class Derivada extends Base {
    final void c() { }
    final void b() { }
    static void d() { }
}

final class InterfazHija implements Servicio {
    void servir() { }
}
