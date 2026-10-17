///[Error:int|6]
// Cuerpo del for que es una declaracion local sin bloque - ln: 6
class A1 {
    void m1()
    {
        for (;;) int x = 1;
    }

    void m2() { }
}

class Init{
    static void main()
    { }
}
