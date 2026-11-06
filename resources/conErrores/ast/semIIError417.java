///[Error:->|22]
// Lambda sin tipo destino: var no puede inferir el tipo de una lambda - ln: 22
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
    static void main()
    {
        var f = x -> x;
    }
}
