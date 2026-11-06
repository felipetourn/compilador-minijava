///[Error:f|22]
// Lambda con distinta cantidad de parametros que el metodo funcional - ln: 22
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
        Op f = (a, b) -> a;
    }
}
