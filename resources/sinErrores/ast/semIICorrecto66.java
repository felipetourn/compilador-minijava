// Metodos genericos con final en distintas combinaciones de modificadores
class Aa {
    final <T> T uno(T x)
    {
        return x;
    }

    public final <T> T dos(T x)
    {
        return x;
    }

    final static <T> T tres(T x)
    {
        return x;
    }
}

class Init{
    static void main()
    { }
}
