// Lambdas parentizadas y ternarios con ramas lambda: en declaraciones, asignacion, argumentos, return, ramas null y variables, ternario anidado, interfaz void y ternarios y parentesis sin lambdas
interface Op1 {
    int apply(int x);
}

interface Accion {
    void ejecutar();
}

class A1 {
    void usar(Op1 f) { }

    Op1 m2(boolean c)
    {
        return c ? (x -> x) : (y -> y + 1);
    }

    void m1(boolean c)
    {
        Op1 f = (x -> x);
        Op1 g = ((x) -> x + 1);
        Op1 h = c ? x -> x : null;
        Op1 i = c ? x -> x : y -> 0;
        Op1 j = c ? f : x -> x;
        Op1 k = c ? x -> x : c ? y -> y : null;
        f = c ? x -> 1 : x -> 2;
        usar(c ? x -> x : null);
        usar((x -> x * 2));
        Accion a = c ? () -> System.println() : null;
        A1 o = c ? new A1() : null;
        int n = (3);
    }
}

class Init{
    static void main()
    { }
}
