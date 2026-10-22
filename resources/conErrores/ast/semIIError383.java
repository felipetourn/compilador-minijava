///[Error:super|28]
// super no puede usarse en los argumentos de la llamada al constructor del padre - ln: 28
class Base {
    int x;

    Base(int n)
    {
    }

    Base(Object o, int k)
    {
    }

    int valor()
    {
        return x;
    }

    static int doble(int n)
    {
        return n * 2;
    }
}

class Hija extends Base {
    Hija()
    {
        super(super.valor());
    }
}

class Init{
    static void main()
    { }
}
