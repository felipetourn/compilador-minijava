///[Error:secreto|39]
// super.secreto() con un metodo privado de la superclase - ln: 39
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
        return super.secreto();
    }
}

class Init{
    static void main()
    { }
}
