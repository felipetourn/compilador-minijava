///[Error:super|39]
// la llamada al constructor del padre en un metodo - ln: 39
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

class Hija extends Base {
    Hija()
    {
        super(1);
    }

    void m2()
    {
        super(2);
    }
}

class Init{
    static void main()
    { }
}
