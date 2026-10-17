///[Error:(|10]
// Un primario parentizado no puede ser base de una sentencia de llamada - ln: 10
class A1 {
    void m2()
    {
    }

    void m1(A1 a)
    {
        (a).m2();
    }
}

class Init{
    static void main()
    { }
}
