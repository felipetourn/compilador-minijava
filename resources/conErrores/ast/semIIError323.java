///[Error:super|34]
// la llamada a un constructor privado del padre - ln: 34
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
        super(true, 1);
    }
}

class Init{
    static void main()
    { }
}
