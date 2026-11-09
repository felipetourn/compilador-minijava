// Llamada generica que solo infiere por el destino en una rama de un ternario
class Alfa {
    static <T> T identidad(T x)
    {
        return x;
    }

    static <T> T crear()
    {
        return null;
    }

    void m(boolean b)
    {
        String s = b ? crear() : "x";
        String t = b ? "y" : Alfa.crear();
    }
}

class Init{
    static void main()
    { }
}
