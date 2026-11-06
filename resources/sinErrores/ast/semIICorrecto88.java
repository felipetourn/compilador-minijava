// Lambdas anidadas sin captura: lambda que devuelve una lambda que solo usa su propio parametro, y lambda pasada como argumento dentro del cuerpo de otra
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

interface Fabrica {
    Op crear(int k);
}

interface Combinador {
    int combinar(Op o, int x);
}

class Init{
    static void main()
    {
        Fabrica f = k -> y -> y * 2;
        Combinador c = (o, x) -> o.aplicar(x);
        int r = c.combinar(z -> z + 1, f.crear(3).aplicar(4));
    }
}
