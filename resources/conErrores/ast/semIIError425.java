///[Error:x|26]
// Parametros repetidos en una lambda - ln: 26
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

interface Doble {
    int combinar(int a, int b);
}

class Init{
    static void main()
    {
        Doble d = (x, x) -> x;
    }
}
