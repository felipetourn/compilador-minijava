///[SinErrores]
// Un metodo no generico puede redefinir a uno generico si coincide con su borrado (como en Java):
// las variables de tipo pasan a Object

class Beta {
}

class Caja<T> {
}

class Padre {
    <T> void m(T x) { }
    <T> T dar() { return null; }
    <T> void caja(Caja<T> c, T[] xs) { }
    <A, B> B dos(A a, B b, int n) { return null; }
}

class Hijo extends Padre {
    void m(Object x) { }
    Object dar() { return null; }
    Object dos(Object a, Object b, int n) { return null; }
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
