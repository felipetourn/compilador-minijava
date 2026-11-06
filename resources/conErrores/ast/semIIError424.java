///[Error:p|22]
// Captura de un parametro del metodo dentro de una lambda - ln: 22
interface Funcion<T> {
    T aplicar(T x);
}

interface Proveedor<T> {
    T dar();
}

interface Op {
    int aplicar(int x);
}

interface Accion {
    void ejecutar(int x);
}

class Init{
    static Op crear(int p)
    {
        return x -> x + p;
    }
}
