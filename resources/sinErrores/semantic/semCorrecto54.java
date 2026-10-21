///[SinErrores]
// Redefinicion de metodos genericos: renombre de parametros de tipo (tambien simultaneo),
// varias generaciones, tipos anidados y arreglos, e implementacion de interfaces

class Beta {
}

class Caja<T> {
}

class Padre {
    <T> T m(T x) { return null; }
    <T, U> void dos(T x, U y) { }
    <T> Caja<T> caja(Caja<T> c, T[] xs) { return null; }
    <T> void igual(T x) { }
    static <T> T estatico(T x) { return null; }
}

class Hijo extends Padre {
    <U> U m(U x) { return null; }
    <U, T> void dos(U x, T y) { }
    <S> Caja<S> caja(Caja<S> c, S[] xs) { return null; }
    <T> void igual(T x) { }
}

class Nieto extends Hijo {
    <V> V m(V x) { return null; }
    <A, B> void dos(A x, B y) { }
}

interface Servicio {
    <T> T procesar(T x);
    <A, B> B mapear(A a, B b);
}

class Impl implements Servicio {
    <X> X procesar(X x) { return null; }
    <C, D> D mapear(C a, D b) { return null; }
}

interface Uno {
    <T> void m(T x);
}

interface Dos {
    <U> void m(U x);
}

interface Tres extends Uno, Dos {
}

class Ambas implements Uno, Dos {
    <S> void m(S x) { }
}

class DeTres implements Tres {
    <R> void m(R x) { }
}
