///[Error:Alfa|29]
// Creacion de un objeto con un constructor privado de otra clase - ln: 29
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
    void m()
    {
        Alfa a = new Alfa(1);
    }
}

class Init{
    static void main()
    { }
}
