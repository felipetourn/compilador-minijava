///[Error:doble|29]
// Llamada a un metodo privado de otra clase - ln: 29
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
    int m(Alfa a)
    {
        return a.doble();
    }
}

class Init{
    static void main()
    { }
}
