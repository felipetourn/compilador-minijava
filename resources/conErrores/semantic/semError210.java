///[Error:m|9]
// Un metodo estatico de la propia clase no implementa un metodo de interfaz

interface Iota {
    void m();
}

class Alfa implements Iota {
    static void m() { }
}
