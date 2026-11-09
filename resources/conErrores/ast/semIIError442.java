///[Error:T|7]
// El parametro de tipo de un metodo generico no esta en alcance en otro metodo - ln: 7
class Alfa {
    <T> void m(T x)
    { }

    void n(T y)
    { }
}

class Init{
    static void main()
    { }
}
