// Super con un metodo estatico publico de otra clase, y super con un parametro seguido de una asignacion
class Alfa {
    static int publico()
    {
        return 5;
    }
}

class Base {
    int x;

    Base(int n)
    {
        x = n;
    }
}

class Hija extends Base {
    int campo;

    Hija()
    {
        super(Alfa.publico());
    }

    Hija(int p)
    {
        super(p);
        campo = p;
    }
}

class Init{
    static void main()
    { }
}
