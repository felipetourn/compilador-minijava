///[Error:m2|11]
// Un metodo static no puede llamar sin receptor a un metodo de instancia - ln: 11
class A1 {
    int m2()
    {
        return 1;
    }

    static void m1()
    {
        var y = m2();
    }
}

class Init{
    static void main()
    { }
}
