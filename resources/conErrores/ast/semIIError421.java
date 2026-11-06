///[Error:->|22]
// Cuerpo de la lambda de tipo int para un metodo funcional que devuelve String - ln: 22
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
        Funcion<String> f = x -> 5;
    }
}
