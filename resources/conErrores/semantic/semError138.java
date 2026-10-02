///[Error:m|9]
// Redefinicion generica con distinto tipo de retorno

class Padre {
    <T> T m(T x) { }
}

class Hijo extends Padre {
    <U> void m(U x) { }
}
