///[SinErrores]
// Un metodo no generico puede redefinir a uno generico si coincide con su borrado (como en Java):
// las variables de tipo pasan a Object y se descartan los argumentos de tipo

class Beta {
}

class Caja<T> {
}

class Padre {
    <T> void m(T x) { }
    <T> T dar() { }
    <T> void caja(Caja<T> c, T[] xs) { }
    <A, B> B dos(A a, B b, int n) { }
}

class Hijo extends Padre {
    void m(Object x) { }
    Object dar() { }
    void caja(Caja c, Object[] xs) { }
    Object dos(Object a, Object b, int n) { }
}

class Nieto extends Hijo {
    void m(Object x) { }
}

interface Generico {
    <T> void usar(T x);
}

class ImplBorrado implements Generico {
    void usar(Object x) { }
}

interface NoGenerico {
    void usar(Object x);
}

class ImplAmbas implements Generico, NoGenerico {
    void usar(Object x) { }
}
