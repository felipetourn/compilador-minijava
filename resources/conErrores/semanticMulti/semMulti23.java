///[Error:a|6][Error:b|7]
// Declarador repetido: se reporta el segundo a, pero b queda declarada y redeclararla es error
class A1 {
    void m1()
    {
        int a, a, b;
        int b;
    }
}

class Init{
    static void main()
    { }
}
