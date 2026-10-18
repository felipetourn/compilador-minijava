///[Error:x|11]
// Parametro de lambda con el nombre de una variable local - ln: 11
interface Op1 {
    int apply(int x);
}

class A1 {
    void m1()
    {
        int x = 1;
        Op1 f = x -> 0;
    }
}

class Init{
    static void main()
    { }
}
