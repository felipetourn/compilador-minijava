///[Error:y|38][Error:secreto|39][Error:super|40][Error:x|45][Error:super|51]
// Super: atributo no declarado, metodo privado del padre, llamada al constructor que no es la primera sentencia, atributo en una lambda y super en un metodo estatico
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

interface Op {
    int aplicar(int n);
}

class Hija extends Base {
    Hija()
    {
        int a = super.y;
        a = super.secreto();
        super(1);
    }

    void m2()
    {
        Op f = n -> super.x;
        f = n -> super.s(n);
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
