///[Error:x|23]
// Parametro de la lambda con el nombre de una variable local ya declarada - ln: 23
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
        var x = 1;
        Op f = x -> x;
    }
}
