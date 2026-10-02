///[Error:m|9]
// Redefinicion con distinta cantidad de parametros de tipo

class Padre {
    <T> T m(T x) { }
}

class Hijo extends Padre {
    <T, U> T m(T x) { }
}
