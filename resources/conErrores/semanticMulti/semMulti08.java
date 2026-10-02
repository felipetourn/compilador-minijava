///[Error:x|12][Error:y|13][Error:Tres|27][Error:Tres|27]
// Atributos redeclarados en la subclase y conflictos de una interfaz con varios ancestros:
// cada uno se reporta y la consolidacion sigue

class Base {
    int x;
    char y;
    private int z;
}

class Derivada extends Base {
    int x;
    char y;
    int z;
}

interface Uno {
    void m();
    void k();
}

interface Dos {
    int m();
    char k();
}

interface Tres extends Uno, Dos {
}

class Cuatro implements Tres {
    void m() { }
    void k() { }
}
