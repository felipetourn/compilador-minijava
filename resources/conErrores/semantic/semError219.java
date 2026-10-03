///[Error:m|9]
// Un metodo private no implementa un metodo de interfaz, aunque la firma coincida exactamente

interface Iota {
    void m();
}

class Alfa implements Iota {
    private void m() { }
}
