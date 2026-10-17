///[Error:m2|11]
// El receptor no tiene m2 sin parametros: la aridad selecciona el metodo - ln: 11
class A1 {
    int m2(int x)
    {
        return x;
    }

    void m1(A1 a)
    {
        var y = a.m2();
    }
}

class Init{
    static void main()
    { }
}
