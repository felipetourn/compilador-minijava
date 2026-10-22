///[Error:secreto|19]
// Un metodo estatico privado de otra clase no puede llamarse en los argumentos de super - ln: 19
class Alfa {
    private static int secreto()
    {
        return 1;
    }
}

class Base {
    Base(int n)
    {
    }
}

class Hija extends Base {
    Hija()
    {
        super(Alfa.secreto());
    }
}

class Init{
    static void main()
    { }
}
