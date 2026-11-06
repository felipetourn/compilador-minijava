///[Error:k|23]
// Captura de una variable local externa dentro de una lambda - ln: 23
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
        var k = 1;
        Op f = x -> x + k;
    }
}
