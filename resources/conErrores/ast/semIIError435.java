///[Error:usar|9]
// Cuerpo de un metodo generico: un valor de T pasado a un parametro Object (sin cota implicita Object) - ln: 9
class Alfa {
    void usar(Object o)
    { }

    <T> void m(T x)
    {
        usar(x);
    }
}

class Init{
    static void main()
    { }
}
