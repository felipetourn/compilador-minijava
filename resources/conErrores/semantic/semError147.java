///[Error:m|9]
// Metodo estatico generico que redefine a uno de instancia

class Padre {
    <T> void m(T x) { }
}

class Hijo extends Padre {
    static <U> void m(U x) { }
}
