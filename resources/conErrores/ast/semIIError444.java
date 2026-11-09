///[Error:x|14]
// Lambdas anidadas: la lambda interna captura el parametro de la externa - ln: 14
interface Op {
    int aplicar(int x);
}

interface Curry {
    Op aplicar(int x);
}

class Alfa {
    void m()
    {
        Curry c = x -> y -> x + y;
    }
}

class Init{
    static void main()
    { }
}
