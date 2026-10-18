///[Error:f|12]
// Ternario con una rama lambda y otra rama que es una llamada void - ln: 12
interface Op1 {
    int apply(int x);
}

class A1 {
    void m2() { }

    void m1(boolean c)
    {
        Op1 f = c ? x -> x : m2();
    }
}

class Init{
    static void main()
    { }
}
