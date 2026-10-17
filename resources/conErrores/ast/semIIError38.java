///[Error:*|6]
// El resultado de la expresion parentizada se sigue operando: int * boolean - ln: 6
class A1 {
    void m1(int a)
    {
        var x = (a + 1) * true;
    }
}

class Init{
    static void main()
    { }
}
