///[Error:super|34]
// la llamada al constructor del padre como cuerpo de un if no es la primera sentencia del constructor - ln: 34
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
    Hija(boolean b)
    {
        if (b) super(1);
    }
}

class Init{
    static void main()
    { }
}
