// Llamada generica que solo infiere por el destino como argumento de un diamante
class Caja<E> {
    Caja(E e)
    { }
}

class Alfa {
    static <T> T crear()
    {
        return null;
    }

    void m()
    {
        Caja<String> c = new Caja<>(crear());
    }
}

class Init{
    static void main()
    { }
}
