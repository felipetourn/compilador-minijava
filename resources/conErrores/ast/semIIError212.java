///[Error:i|12]
// Lambda que captura la variable de un for clasico - ln: 12
interface Op1 {
    int apply(int x);
}

class A1 {
    void m1()
    {
        for (int i = 0; i < 3; i++)
        {
            Op1 f = x -> x + i;
        }
    }
}

class Init{
    static void main()
    { }
}
