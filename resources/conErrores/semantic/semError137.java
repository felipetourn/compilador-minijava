///[Error:m|12]
// Redefinicion generica con un parametro de distinto tipo

class Beta {
}

class Padre {
    <T> T m(T x) { }
}

class Hijo extends Padre {
    <U> U m(Beta x) { }
}
