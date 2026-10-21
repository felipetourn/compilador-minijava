///[Error:super|34]
// la llamada al constructor del padre sin un constructor con esa cantidad de parametros - ln: 34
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
        super(1, 2, 3);
    }
}

class Init{
    static void main()
    { }
}
