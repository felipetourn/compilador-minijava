///[Error:m2|6]
// La clase B1 no declara un metodo m2 sin parametros - ln: 6
class A1 {
    void m1()
    {
        var x = B1.m2();
    }
}

class B1 { }

class Init{
    static void main()
    { }
}
