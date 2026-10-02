///[SinErrores]
// Redefinicion de metodos genericos: renombre de parametros de tipo (tambien simultaneo),
// varias generaciones, tipos anidados y arreglos, e implementacion de interfaces

class Beta {
}

class Caja<T> {
}

class Padre {
    <T> T m(T x) { }
    <T, U> void dos(T x, U y) { }
    <T> Caja<T> caja(Caja<T> c, T[] xs) { }
    <T> void igual(T x) { }
    static <T> T estatico(T x) { }
}

class Hijo extends Padre {
    <U> U m(U x) { }
    <U, T> void dos(U x, T y) { }
    <S> Caja<S> caja(Caja<S> c, S[] xs) { }
    <T> void igual(T x) { }
}

class Nieto extends Hijo {
    <V> V m(V x) { }
    <A, B> void dos(A x, B y) { }
}

interface Servicio {
    <T> T procesar(T x);
    <A, B> B mapear(A a, B b);
}

class Impl implements Servicio {
    <X> X procesar(X x) { }
    <C, D> D mapear(C a, D b) { }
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
