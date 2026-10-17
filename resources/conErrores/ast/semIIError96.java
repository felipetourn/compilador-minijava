///[Error:x|10]
// Una llamada void en medio de la cadena no permite seguir seleccionando - ln: 10
class A1 {
    void m2()
    {
    }

    void m1(A1 a)
    {
        var y = a.m2().x;
    }
}

class Init{
    static void main()
    { }
}
