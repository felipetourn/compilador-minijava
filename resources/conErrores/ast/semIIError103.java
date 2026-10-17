///[Error:=|6]
// Un primario parentizado no puede ser base de un destino de asignacion, tampoco con indexacion - ln: 6
class A1 {
    void m1(int[] v)
    {
        (v)[0] = 1;
    }
}

class Init{
    static void main()
    { }
}
