///[Error:m1|6]
// Cuerpo de un for con condicion constante false: inalcanzable - ln: 6
class A1 {
    void m1()
    {
        for (; 1 > 2;) m1();
    }
}

class Init{
    static void main()
    { }
}
