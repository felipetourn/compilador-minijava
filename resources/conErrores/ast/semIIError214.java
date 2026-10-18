///[Error:a|12]
// Lambda que usa un atributo sin receptor - ln: 12
interface Op1 {
    int apply(int x);
}

class A1 {
    int a;

    void m1()
    {
        Op1 f = x -> a;
    }
}

class Init{
    static void main()
    { }
}
