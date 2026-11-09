// Metodo generico: comparaciones == entre valores del mismo parametro de tipo y con null, locales y arreglos de T
class Alfa {
    <T> boolean igual(T x, T y)
    {
        return x == y;
    }

    <T> boolean nulo(T x)
    {
        return x == null;
    }

    <T> T primero(T[] a)
    {
        T y = a[0];
        T z;
        z = y;
        return z;
    }

    <T> T nada(T x)
    {
        return null;
    }
}

class Init{
    static void main()
    { }
}
