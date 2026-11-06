///[Error:f|27]
// Lambda cuyo destino es una interfaz con dos metodos (no funcional) - ln: 27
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

interface DosMetodos {
    int uno(int x);
    int dos(int x);
}

class Init{
    static void main()
    {
        DosMetodos f = x -> x;
    }
}
