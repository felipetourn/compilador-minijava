///[Error:x|31][Error:doble|32][Error:triple|33][Error:Alfa|34][Error:x|35]
// Visibilidad: atributo, metodo, metodo estatico y constructor privados de otra clase y atributo privado del ancestro a traves de una subclase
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
    void m(Alfa a, Beta b)
    {
        int n = a.x;
        n = a.doble();
        n = Alfa.triple(1);
        Alfa otro = new Alfa(2);
        n = b.x;
        n = a.y + b.y;
    }
}

class Init{
    static void main()
    { }
}
