///[Error:m|9]
// Implementacion de un metodo generico de interfaz con distinta cantidad de parametros de tipo

interface Servicio {
    <T> void m(T x);
}

class Impl implements Servicio {
    <A, B> void m(A x) { }
}
