///[Error:Foo|6]
// La clase de una llamada estatica debe estar declarada - ln: 6
class A1 {
    void m1()
    {
        var x = Foo.m2();
    }
}

class Init{
    static void main()
    { }
}
