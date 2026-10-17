///[Error:m2|11]
// No existe m2 con 2 parametros: la aridad selecciona el metodo - ln: 11
class A1 {
    int m2(int x)
    {
        return x;
    }

    void m1()
    {
        var y = m2(1, 2);
    }
}

class Init{
    static void main()
    { }
}
