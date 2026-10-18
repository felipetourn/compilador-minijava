///[Error:m2|15]
// Lambda que llama a un metodo de instancia sin receptor - ln: 15
interface Op1 {
    int apply(int x);
}

class A1 {
    int m2(int y)
    {
        return y;
    }

    void m1()
    {
        Op1 f = x -> m2(x);
    }
}

class Init{
    static void main()
    { }
}
