///[Error:a|10]
// Parametro repetido en una lambda - ln: 10
interface Op2 {
    int apply(int a, int b);
}

class A1 {
    void m1()
    {
        Op2 f = (a, a) -> 0;
    }
}

class Init{
    static void main()
    { }
}
