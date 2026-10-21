///[Error:super|35]
// la llamada al constructor del padre no es la primera sentencia del constructor - ln: 35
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
        int a = 1;
        super(a);
    }
}

class Init{
    static void main()
    { }
}
