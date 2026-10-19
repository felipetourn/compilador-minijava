///[Error:doble|29]
// Metodo privado del padre llamado por nombre simple dentro de la subclase - ln: 29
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
        return doble();
    }
}

class Init{
    static void main()
    { }
}
