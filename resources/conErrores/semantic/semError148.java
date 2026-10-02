///[Error:m|9]
// Metodo de instancia generico que redefine a uno estatico

class Padre {
    static <T> void m(T x) { }
}

class Hijo extends Padre {
    <U> void m(U x) { }
}
