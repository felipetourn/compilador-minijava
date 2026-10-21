///[Error:->|10]
// El cuerpo de una lambda no convierte float a int - ln: 10
interface Op {
    int aplicar(int x);
}

class A1 {
    void m1()
    {
        Op f = x -> 1.5f;
    }
}

class Init{
    static void main()
    { }
}
