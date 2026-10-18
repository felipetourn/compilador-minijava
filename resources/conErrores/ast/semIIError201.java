///[Error:->|12]
// Cuerpo de lambda incorrecto en un argumento - ln: 12
interface Op1 {
    int apply(int x);
}

class A1 {
    void usar(Op1 f) { }

    void m1()
    {
        usar(x -> true);
    }
}

class Init{
    static void main()
    { }
}
