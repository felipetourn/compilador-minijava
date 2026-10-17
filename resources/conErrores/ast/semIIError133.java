///[Error:for|6]
// Actualizacion del for que es una llamada a metodo (decision propia: solo asignacion o ++/--) - ln: 6
class A1 {
    void m1()
    {
        for (int i = 0; i < 3; m2()) { }
    }

    void m2() { }
}

class Init{
    static void main()
    { }
}
