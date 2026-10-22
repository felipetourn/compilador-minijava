///[Error:campo|30]
// Un atributo propio no puede usarse en los argumentos de la llamada al constructor del padre - ln: 30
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
    int campo;

    Hija()
    {
        super(campo);
    }
}

class Init{
    static void main()
    { }
}
