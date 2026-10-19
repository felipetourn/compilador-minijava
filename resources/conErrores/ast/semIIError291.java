///[Error:triple|29]
// Llamada a un metodo estatico privado de otra clase a traves de la clase - ln: 29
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
    int m()
    {
        return Alfa.triple(2);
    }
}

class Init{
    static void main()
    { }
}
