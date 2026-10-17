///[Error:i|7]
// La variable del primer for no es visible en la condicion de un segundo for - ln: 7
class A1 {
    void m1()
    {
        for (int i = 0; i < 3; i++) { }
        for (; i < 3; ) { }
    }

    void m2() { }
}

class Init{
    static void main()
    { }
}
