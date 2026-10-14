// Parametro de tipo de la clase en un constructor y parametro de un metodo generico en locales
class A1<T> {
    A1()
    {
        T x;
    }

    <U> void m1()
    {
        U y;
        T z;
    }
}

class Init{
    static void main()
    { }
}
