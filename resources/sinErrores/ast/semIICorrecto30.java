// Lambdas como argumentos de un metodo propio, de un metodo estatico, de un constructor y de un metodo encadenado
interface Op1 {
    int apply(int x);
}

class Util {
    static int aplicar(Op1 f, int v)
    {
        return f.apply(v);
    }
}

class Caja {
    Op1 g;

    Caja(Op1 f)
    {
        g = f;
    }
}

class A1 {
    int usar(Op1 f)
    {
        return f.apply(1);
    }

    void m1(A1 otro)
    {
        int a = usar(x -> x + 1);
        int b = Util.aplicar((x) -> x * x, 3);
        Caja c = new Caja(x -> 0);
        int d = otro.usar(x -> x);
    }
}

class Init{
    static void main()
    { }
}
