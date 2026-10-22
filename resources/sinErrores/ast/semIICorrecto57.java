// Lambda en Alfa: un atributo privado propio se accede a traves del parametro de tipo Alfa
interface Func {
    int aplicar(Alfa a);
}

class Alfa {
    private int valor;

    void m1()
    {
        Func f = a -> a.valor;
    }
}

class Init{
    static void main()
    { }
}
