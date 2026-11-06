///[Error:f|25]
// Lambda cuyo destino es una clase - ln: 25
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

class Caja {
}

class Init{
    static void main()
    {
        Caja f = x -> x;
    }
}
