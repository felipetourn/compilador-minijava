// Super: argumentos de la llamada al constructor del padre con parametros, metodos estaticos, creaciones, null y expresiones, sin usar this ni miembros de instancia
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

class Alfa {
}

class Hija extends Base {
    int campo;

    Hija()
    {
        super(doble(3));
    }

    Hija(int p)
    {
        super(p + 1);
        campo = p;
    }

    Hija(String s, int p)
    {
        super(Base.doble(p));
        this.campo = super.valor();
    }

    Hija(boolean b, char c, int k)
    {
        super(new Alfa(), k);
    }

    Hija(int a, int b, int c, int d)
    {
        super(null, a);
    }
}

class Init{
    static void main()
    { }
}
