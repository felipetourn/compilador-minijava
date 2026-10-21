///[Error:m1|7]
// Sentencia despues de un while con condicion constante true: inalcanzable - ln: 7
class A1 {
    void m1()
    {
        while (true) { }
        m1();
    }
}

class Init{
    static void main()
    { }
}
