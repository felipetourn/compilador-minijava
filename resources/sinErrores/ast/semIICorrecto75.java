// Metodo generico que llama a otro infiriendo con su propio parametro de tipo, de instancia y estatico
class Aa {
    <T> T identidad(T x)
    {
        return x;
    }

    <U> U reenviar(U x)
    {
        return identidad(x);
    }

    static <T> T est(T x)
    {
        return x;
    }

    static <U> U reenviarEst(U x)
    {
        return Aa.est(x);
    }
}

class Init{
    static void main()
    { }
}
