///[Error:Nada|10][Error:Alfa|9]
// Silenciar la cascada no tapa el contrato: si el metodo rechazado tiene otra aridad que la
// que pide la interfaz, ese metodo nunca se escribio y el error se reporta igual

interface Iota {
    void m(int a);
}

class Alfa implements Iota {
    void m(Nada a, Nada b) { }
}
