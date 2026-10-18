///[Error:n|11]
// Lambda que captura una variable local - ln: 11
interface Op1 {
    int apply(int x);
}

class A1 {
    void m1()
    {
        int n = 1;
        Op1 f = x -> x + n;
    }
}

class Init{
    static void main()
    { }
}
