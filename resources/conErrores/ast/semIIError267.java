///[Error:Caja|16]
// Diamante como argumento de un metodo: infiere del parametro y falla su argumento - ln: 16
class Caja<T> {
    Caja(T x)
    {
    }
}

class A1 {
    void m2(Caja<String> c)
    {
    }

    void m1()
    {
        m2(new Caja<>(5));
    }
}

class Init{
    static void main()
    { }
}
