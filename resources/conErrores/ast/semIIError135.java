///[Error:for|6]
// Actualizacion del for que es un postfijo parentizado (como en Java, no es una sentencia) - ln: 6
class A1 {
    void m1()
    {
        for (int i = 0; i < 3; (i++)) { }
    }

    void m2() { }
}

class Init{
    static void main()
    { }
}
