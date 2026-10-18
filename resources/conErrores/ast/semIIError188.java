///[Error:aplicar|17]
// Lambda con cantidad de parametros incorrecta como argumento de un metodo estatico - ln: 17
interface Op1 {
    int apply(int x);
}

class Util {
    static int aplicar(Op1 f, int v)
    {
        return f.apply(v);
    }
}

class A1 {
    void m1()
    {
        int n = Util.aplicar(() -> 1, 3);
    }
}

class Init{
    static void main()
    { }
}
