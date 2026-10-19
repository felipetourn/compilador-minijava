///[Error:x|31]
// Atributo privado de un ancestro accedido a traves de una subclase - ln: 31
class Alfa {
    private int x;
    public int y;

    private Alfa(int v)
    {
    }

    public Alfa()
    {
    }

    private int doble()
    {
        return x * 2;
    }

    private static int triple(int v)
    {
        return v * 3;
    }
}

class Beta extends Alfa { }

class Gamma {
    int m(Beta b)
    {
        return b.x;
    }
}

class Init{
    static void main()
    { }
}
