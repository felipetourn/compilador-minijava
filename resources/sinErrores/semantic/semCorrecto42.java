///[SinErrores]
// Ancestro generico sin argumento sin redefiniciones

class Caja<T> {
    T contenido;
    T obtener() { return null; }
}

class Hijo extends Caja {
    int propio;
}
