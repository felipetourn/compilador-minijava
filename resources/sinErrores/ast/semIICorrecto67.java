// Metodos genericos estaticos con y sin visibilidad y con final despues de static
class Aa {
    static <T> T uno(T x)
    {
        return x;
    }

    public static <T> T dos(T x)
    {
        return x;
    }

    static final <T> T tres(T x)
    {
        return x;
    }
}

class Init{
    static void main()
    { }
}
