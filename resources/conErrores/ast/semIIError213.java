///[Error:n|13]
// Lambda que captura una variable local en un argumento - ln: 13
interface Op1 {
    int apply(int x);
}

class A1 {
    void usar(Op1 f) { }

    void m1()
    {
        int n = 2;
        usar(x -> x * n);
    }
}

class Init{
    static void main()
    { }
}
