///[Error:m|10]
// Con la clave ocupada, la falta de acceso se reporta antes que el desajuste de la firma: el
// metodo es private y ademas no coincide

interface Iota {
    void m(int n);
}

class Alfa implements Iota {
    private void m(String s) { }
}
