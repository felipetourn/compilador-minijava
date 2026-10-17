///[Error:B1|12]
// Declarar un constructor elimina el constructor por defecto - ln: 12
class B1 {
    B1(int x)
    {
    }
}

class A1 {
    void m1()
    {
        var b = new B1();
    }
}

class Init{
    static void main()
    { }
}
