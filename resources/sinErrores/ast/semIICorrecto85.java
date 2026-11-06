// Minilambdas en distintos contextos: inicializacion de atributo, argumento de constructor, retorno, ternario con una rama null, comparacion con null y reasignacion de la variable a otra lambda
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

class Caja {
    Op guardada;
    Op inicial = x -> x * 2;

    Caja(Op o)
    {
        guardada = o;
    }

    Op devolver()
    {
        return x -> x + 1;
    }
}

class Init{
    static void main()
    {
        var c = new Caja(x -> x - 1);
        Op o = c.devolver();
        var b = true;
        Op t = b ? x -> x : null;
        boolean nulo = o == null;
        o = x -> x * 3;
        int r = c.inicial.aplicar(2) + c.guardada.aplicar(3) + o.aplicar(4);
    }
}
