///[Error:B1|6]
// B1 solo tiene el constructor por defecto, sin parametros - ln: 6
class A1 {
    void m1()
    {
        var x = new B1(1);
    }
}

class B1 { }

class Init{
    static void main()
    { }
}
