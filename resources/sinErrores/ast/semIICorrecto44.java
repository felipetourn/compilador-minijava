// Visibilidad: miembros privados usados desde su propia clase (por nombre simple, con this, sobre otra instancia, estaticos, constructor privado, diamante, en inicializadores de atributos y en lambdas) y miembros publicos, explicitos o por omision, desde otras clases y subclases
interface Op {
    int aplicar(int n);
}

class Alfa {
    private int x;
    public int y;
    int z;
    private int w = x + 1;

    private Alfa(int v)
    {
        x = v;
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

    public int usar(Alfa otra)
    {
        int a = otra.x + this.x + x + w;
        a = otra.doble() + doble() + this.doble();
        a = Alfa.triple(a) + triple(a);
        Alfa nueva = new Alfa(3);
        Op f = n -> Alfa.triple(n);
        return nueva.x + a;
    }
}

class Caja<T> {
    private T dato;

    private Caja(T d)
    {
        dato = d;
    }

    public Caja()
    {
    }

    Caja<T> copia()
    {
        Caja<T> c = new Caja<>(dato);
        c.dato = dato;
        return c;
    }
}

class Beta extends Alfa {
    private int propio;

    int usarB(Alfa a, Beta b)
    {
        return a.y + b.y + z + y + usar(a) + b.usar(a) + propio + b.propio;
    }
}

class Gamma {
    int m(Alfa a, Beta b)
    {
        Alfa nueva = new Alfa();
        Caja<String> c = new Caja<>();
        Caja<String> d = new Caja<String>();
        return a.y + a.z + b.usar(a) + nueva.y;
    }
}

class Init{
    static void main()
    { }
}
