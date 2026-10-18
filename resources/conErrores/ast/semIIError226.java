///[Error:->|12]
// Ternario con rama lambda de cuerpo incorrecto como argumento - ln: 12
interface Op1 {
    int apply(int x);
}

class A1 {
    void usar(Op1 f) { }

    void m1(boolean c)
    {
        usar(c ? x -> true : null);
    }
}

class Init{
    static void main()
    { }
}
