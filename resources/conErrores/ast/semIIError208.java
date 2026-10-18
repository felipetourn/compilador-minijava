///[Error:p|10]
// Lambda que captura un parametro del metodo - ln: 10
interface Op1 {
    int apply(int x);
}

class A1 {
    void m1(int p)
    {
        Op1 f = x -> p;
    }
}

class Init{
    static void main()
    { }
}
