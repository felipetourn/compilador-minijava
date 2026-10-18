///[Error:?|10]
// Ternario con rama lambda y condicion no boolean - ln: 10
interface Op1 {
    int apply(int x);
}

class A1 {
    void m1()
    {
        Op1 f = 5 ? x -> x : null;
    }
}

class Init{
    static void main()
    { }
}
