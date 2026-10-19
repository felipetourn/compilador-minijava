///[Error:x|29]
// Atributo privado del padre usado por nombre simple dentro de la subclase - ln: 29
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

class Beta extends Alfa {
    int m()
    {
        return x;
    }
}

class Init{
    static void main()
    { }
}
