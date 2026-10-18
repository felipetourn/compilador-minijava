///[Error:->|6]
// Lambda como inicializacion de var, no hay tipo destino - ln: 6
class A1 {
    void m1()
    {
        var f = x -> x;
    }
}

class Init{
    static void main()
    { }
}
