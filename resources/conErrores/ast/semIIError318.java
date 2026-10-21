///[Error:n|39]
// super.n() con un metodo que no esta declarado en la superclase - ln: 39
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

    int m2()
    {
        return super.n();
    }
}

class Init{
    static void main()
    { }
}
