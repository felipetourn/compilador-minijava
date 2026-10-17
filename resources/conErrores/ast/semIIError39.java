///[Error:&&|6]
// Los parentesis anidados conservan el tipo de la expresion interna (int) - ln: 6
class A1 {
    void m1()
    {
        var x = ((1 + 2)) && true;
    }
}

class Init{
    static void main()
    { }
}
