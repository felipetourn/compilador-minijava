///[SinErrores]
// Ancestro generico sin argumento sin redefiniciones

class Caja<T> {
    T contenido;
    T obtener() { }
}

class Hijo extends Caja {
    int propio;
}
