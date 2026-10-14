///[Error:a|7]
// Acceso a un atributo sin receptor desde un metodo estatico - ln: 7
class A1 {
    int a;
    static void m1()
    {
        var x = a;
    }
}

class Init{
    static void main()
    { }
}
