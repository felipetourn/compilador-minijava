///[Error:{|6]
// Cuerpo de un while con condicion constante false: inalcanzable - ln: 6
class A1 {
    void m1()
    {
        while (false) { m1(); }
    }
}

class Init{
    static void main()
    { }
}
