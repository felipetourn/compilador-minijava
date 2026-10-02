///[Error:s|9]
// Un metodo estatico final tampoco puede ocultarse con otro estatico

class Base {
    static final void s() { }
}

class Derivada extends Base {
    static void s() { }
}
