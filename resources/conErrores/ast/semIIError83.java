///[Error:=|8]
// Un primario parentizado no puede ser base de un destino de asignacion - ln: 8
class A1 {
    int x;

    void m1(A1 a)
    {
        (a).x = 3;
    }
}

class Init{
    static void main()
    { }
}
