///[Error:+|10]
// El resultado de una llamada void no puede ser operando - ln: 10
class A1 {
    void m2()
    {
    }

    void m1()
    {
        var y = m2() + 1;
    }
}

class Init{
    static void main()
    { }
}
