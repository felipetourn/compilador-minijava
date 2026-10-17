///[Error:for|7]
// Inicializacion del for que es un postfijo (decision propia: solo asignacion o declaracion) - ln: 7
class A1 {
    void m1()
    {
        int i = 0;
        for (i++; i < 3; i = i + 1) { }
    }

    void m2() { }
}

class Init{
    static void main()
    { }
}
