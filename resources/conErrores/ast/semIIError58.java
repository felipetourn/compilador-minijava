///[Error:return|10]
// El resultado de una llamada void no puede retornarse en un metodo int - ln: 10
class A1 {
    void m2()
    {
    }

    int m1()
    {
        return m2();
    }
}

class Init{
    static void main()
    { }
}
