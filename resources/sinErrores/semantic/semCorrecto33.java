///[SinErrores]
// Clases con el mismo nombre de parametro de tipo, cada una usa el suyo

class Caja<T> {
    T obtener() { }
}

class Lista<T> {
    Caja<T> primera;
    T ultimo() { }
}
