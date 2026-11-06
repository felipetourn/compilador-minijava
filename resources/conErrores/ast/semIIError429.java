///[Error:f|26]
// Lambda cuyo destino es una interfaz cuyo unico metodo es generico (no funcional, como en Java) - ln: 26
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

interface Generico {
    <T> T id(T x);
}

class Init{
    static void main()
    {
        Generico f = x -> x;
    }
}
