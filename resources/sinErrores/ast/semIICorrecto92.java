// Minilambdas en constructores y en la llamada a super, interfaz funcional por herencia multiple del mismo metodo, lambdas que devuelven lambdas y ternario de lambdas void
interface Op {
    int aplicar(int x);
}

interface OpA {
    int aplicar(int x);
}

interface OpAB extends Op, OpA { }

interface Funcion<T> {
    T aplicar(T x);
}

interface Accion {
    void ejecutar(int x);
}

class Base {
    Base(Op f)
    { }
}

class Alfa extends Base {
    Alfa()
    {
        super(x -> x * 2);
        Op f = x -> x;
    }

    static void nada(int i)
    { }

    void m(boolean b)
    {
        OpAB g = x -> x + 1;
        Funcion<Op> h = f -> f;
        Funcion<Op> k = f -> x -> x;
        Accion a = b ? x -> Alfa.nada(x) : x -> Alfa.nada(-x);
    }
}

class Init{
    static void main()
    { }
}
