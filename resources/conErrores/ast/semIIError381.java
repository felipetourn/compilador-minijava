///[Error:propio|28]
// Un metodo de instancia no puede llamarse en los argumentos de la llamada al constructor del padre - ln: 28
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
        super(propio());
    }

    int propio()
    {
        return 1;
    }
}

class Init{
    static void main()
    { }
}
