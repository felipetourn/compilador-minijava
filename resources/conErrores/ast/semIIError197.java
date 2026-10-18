///[Error:y|10]
// Variable no declarada en el cuerpo de una lambda - ln: 10
interface Op1 {
    int apply(int x);
}

class A1 {
    void m1()
    {
        Op1 f = x -> y;
    }
}

class Init{
    static void main()
    { }
}
