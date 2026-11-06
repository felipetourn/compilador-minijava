///[Error:length|22]
// Uso del parametro de la lambda con su tipo: un int no tiene atributos - ln: 22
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
        Op f = x -> x.length;
    }
}
