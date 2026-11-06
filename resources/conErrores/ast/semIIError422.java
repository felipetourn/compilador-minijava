///[Error:->|22]
// Lambda void cuyo cuerpo no es una expresion sentencia - ln: 22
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
        Accion a = x -> x + 1;
    }
}
