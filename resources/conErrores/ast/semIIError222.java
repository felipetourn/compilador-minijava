///[Error:f|10]
// Ternario con una rama lambda y otra rama int - ln: 10
interface Op1 {
    int apply(int x);
}

class A1 {
    void m1(boolean c)
    {
        Op1 f = c ? x -> x : 5;
    }
}

class Init{
    static void main()
    { }
}
