///[Error:->|10]
// Lambda parentizada con cuerpo incompatible - ln: 10
interface Op1 {
    int apply(int x);
}

class A1 {
    void m1()
    {
        Op1 f = (x -> true);
    }
}

class Init{
    static void main()
    { }
}
