///[Error:for|6]
// Inicializacion del for que es una llamada a metodo (decision propia: solo asignacion o declaracion) - ln: 6
class A1 {
    void m1()
    {
        for (m2(); ; ) { }
    }

    void m2() { }
}

class Init{
    static void main()
    { }
}
