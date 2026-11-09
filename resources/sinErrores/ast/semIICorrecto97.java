// Llamada generica encadenada o con super que solo infiere por el destino, como argumento y en un ternario
class Alfa {
    <T> T identidad(T x)
    {
        return x;
    }

    <T> T crear()
    {
        return null;
    }

    void m(boolean b)
    {
        String s = identidad(this.crear());
        String t = b ? this.crear() : "x";
    }
}

class Beta extends Alfa {
    void k()
    {
        String s = identidad(super.crear());
    }
}

class Init{
    static void main()
    { }
}
