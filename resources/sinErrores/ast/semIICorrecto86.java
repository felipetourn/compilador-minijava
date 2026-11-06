// Interfaces funcionales: metodo heredado de otra interfaz, interfaz que redeclara toString ademas del metodo funcional, e interfaz generica instanciada con un generico anidado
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

interface OpHija extends Op {
}

interface ConTexto {
    String toString();
    int valor();
}

class Caja<T> {
    T dato;
}

class Init{
    static void main()
    {
        OpHija h = x -> x + 1;
        ConTexto t = () -> 5;
        Funcion<Caja<String>> f = x -> x;
        int r = h.aplicar(1) + t.valor();
        Caja<String> c = f.aplicar(new Caja<String>());
    }
}
