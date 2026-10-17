///[Error:for|6]
// Condicion del for que no es booleana - ln: 6
class A1 {
    void m1()
    {
        for (int i = 0; i; i++) { }
    }

    void m2() { }
}

class Init{
    static void main()
    { }
}
