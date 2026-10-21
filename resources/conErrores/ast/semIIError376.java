///[Error:m1|7]
// Condicion float constante: la sentencia despues de un while que nunca termina es inalcanzable - ln: 7
class A1 {
    void m1()
    {
        while (1.5f > 1) { }
        m1();
    }
}

class Init{
    static void main()
    { }
}
