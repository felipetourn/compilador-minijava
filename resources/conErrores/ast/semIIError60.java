///[Error:v|10]
// No se puede inferir el tipo de una variable var desde una llamada void - ln: 10
class A1 {
    void m2()
    {
    }

    void m1()
    {
        var v = m2();
    }
}

class Init{
    static void main()
    { }
}
