// Llamada generica anidada con null: el destino de la externa llega a la interna
class Alfa {
    static <T> T identidad(T x)
    {
        return x;
    }

    static <T> T crear()
    {
        return null;
    }

    void m()
    {
        String s = identidad(identidad(null));
    }
}

class Init{
    static void main()
    { }
}
