///[Error:m2|14]
// El resultado de una llamada void no puede ser argumento - ln: 14
class A1 {
    void m3()
    {
    }

    void m2(int x)
    {
    }

    void m1()
    {
        var y = m2(m3());
    }
}

class Init{
    static void main()
    { }
}
