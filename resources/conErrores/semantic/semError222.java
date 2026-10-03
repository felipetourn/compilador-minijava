///[Error:m|9]
// Un metodo private final tampoco implementa un metodo de interfaz

interface Iota {
    void m();
}

class Alfa implements Iota {
    private final void m() { }
}
