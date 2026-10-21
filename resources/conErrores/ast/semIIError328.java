///[Error:z|32]
// super en la inicializacion de un atributo con un atributo que no existe en el padre - ln: 32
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
    int w = super.z;

    Hija()
    {
        super(1);
    }
}

class Init{
    static void main()
    { }
}
