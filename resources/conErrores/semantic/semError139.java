///[Error:m|9]
// El renombre de parametros de tipo es posicional: <T, U> m(U, T) no redefine a <T, U> m(T, U)

class Padre {
    <T, U> void m(T x, U y) { }
}

class Hijo extends Padre {
    <T, U> void m(U x, T y) { }
}
