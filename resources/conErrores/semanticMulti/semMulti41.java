///[Error:y|34][Error:secreto|35][Error:super|36][Error:super|41]
// Super: atributo no declarado, metodo privado del padre, llamada al constructor que no es la primera sentencia y super en un metodo estatico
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
        int a = super.y;
        a = super.secreto();
        super(1);
    }

    static void m3()
    {
        int b = super.s(1);
    }
}

class Init{
    static void main()
    { }
}
