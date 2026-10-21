///[Error:x|43]
// super.x dentro de una lambda: un atributo de instancia no puede usarse en una lambda - ln: 43
class Base {
    int x;
    private int oculto;

    Base(int n)
    {
    }

    private Base(boolean b, int n)
    {
    }

    int m()
    {
        return x;
    }

    private int secreto()
    {
        return oculto;
    }

    static int s(int n)
    {
        return n;
    }
}

interface Op {
    int aplicar(int n);
}

class Hija extends Base {
    Hija()
    {
        super(1);
    }

    void m2()
    {
        Op f = n -> super.x;
    }
}

class Init{
    static void main()
    { }
}
