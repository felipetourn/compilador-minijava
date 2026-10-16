///[Error:&&|6]
// Los binarios no tienen precedencia y asocian a izquierda: (true && 1) < 2 - ln: 6
class A1 {
    void m1()
    {
        var b = true && 1 < 2;
    }
}

class Init{
    static void main()
    { }
}
