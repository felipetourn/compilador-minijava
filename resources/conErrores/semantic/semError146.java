///[Error:m|13]
// Un nieto generico no redefine al metodo no generico que su padre tomo por borrado

class Padre {
    <T> void m(T x) { }
}

class Hijo extends Padre {
    void m(Object x) { }
}

class Nieto extends Hijo {
    <T> void m(T x) { }
}
