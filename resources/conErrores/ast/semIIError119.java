///[Error:Foo|6]
// El tipo base de una creacion de arreglo debe estar declarado - ln: 6
class A1 {
    void m1()
    {
        var x = new Foo[3];
    }
}

class Init{
    static void main()
    { }
}
