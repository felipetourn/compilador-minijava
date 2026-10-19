///[Error:x|27]
// Atributo privado de otra clase en la inicializacion de un atributo - ln: 27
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

class Gamma {
    int y = new Alfa().x;
}

class Init{
    static void main()
    { }
}
