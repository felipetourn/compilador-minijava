///[Error:procesar|12]
// Implementacion de un metodo generico de interfaz con distinto tipo de parametro

class Beta {
}

interface Servicio {
    <T> T procesar(T x);
}

class Impl implements Servicio {
    <U> U procesar(Beta x) { }
}
