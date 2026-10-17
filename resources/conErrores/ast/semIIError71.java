///[Error:A1|6]
// Una clase no generica no puede recibir argumento de tipo en una creacion - ln: 6
class A1 {
    void m1()
    {
        var x = new A1<String>();
    }
}

class Init{
    static void main()
    { }
}
