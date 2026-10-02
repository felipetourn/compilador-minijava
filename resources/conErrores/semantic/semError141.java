///[Error:m|12]
// Un metodo no generico solo redefine a uno generico si coincide con su borrado

class Beta {
}

class Padre {
    <T> void m(T x) { }
}

class Hijo extends Padre {
    void m(Beta x) { }
}
