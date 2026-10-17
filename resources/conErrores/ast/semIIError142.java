///[Error:i|6]
// Inicializacion var del for con null - ln: 6
class A1 {
    void m1()
    {
        for (var i = null; ; ) { }
    }

    void m2() { }
}

class Init{
    static void main()
    { }
}
