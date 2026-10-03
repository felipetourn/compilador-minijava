///[Error:Alfa|10]
// El control es por clave (nombre, aridad) y no por nombre: un private con otra aridad no
// implementa nada, y el error se reporta sobre el nombre de la clase

interface Iota {
    void m();
    void n();
}

class Alfa implements Iota {
    private void m(int n) { }
    public void n() { }
}
