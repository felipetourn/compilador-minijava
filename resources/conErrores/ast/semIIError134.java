///[Error:for|6]
// Actualizacion del for que es una expresion sin efecto - ln: 6
class A1 {
    void m1()
    {
        for (int i = 0; i < 3; i + 1) { }
    }

    void m2() { }
}

class Init{
    static void main()
    { }
}
