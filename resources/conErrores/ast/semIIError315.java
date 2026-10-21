///[Error:super|39]
// super en un metodo estatico - ln: 39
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

    static int m2()
    {
        return super.s(1);
    }
}

class Init{
    static void main()
    { }
}
