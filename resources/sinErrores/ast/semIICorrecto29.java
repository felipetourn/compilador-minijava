// Lambdas en declaraciones, asignaciones y return: sin parametros, uno sin y con parentesis, varios, cuerpo void que es una llamada, asignacion a atributo, lambda en metodo estatico y uso del metodo de la interfaz
interface Op1 {
    int apply(int x);
}

interface Op2 {
    int apply(int a, int b);
}

interface Constante {
    int valor();
}

interface Accion {
    void ejecutar();
}

class A1 {
    Op1 f;

    Op1 m1()
    {
        Op2 suma = (a, b) -> a + b;
        Op1 doble = x -> x * 2;
        Op1 id = (x) -> x;
        Constante c = () -> 7;
        Accion acc = () -> System.printIln(3);
        f = y -> y - 1;
        int r = suma.apply(doble.apply(1), c.valor());
        acc.ejecutar();
        return n -> n + 1;
    }

    static void m2()
    {
        Op1 neg = x -> -x;
        int v = neg.apply(4);
    }
}

class Init{
    static void main()
    { }
}
