// Llamada generica cuyo argumento de tipo solo lo fija el destino, usada como argumento de otro metodo generico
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
        String s = identidad(crear());
        String t = Alfa.identidad(Alfa.crear());
    }
}

class Init{
    static void main()
    { }
}
