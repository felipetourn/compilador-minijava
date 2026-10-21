///[Error:+|6]
// Un boolean no es operando de un operador aritmetico aunque el otro sea char - ln: 6
class A1 {
    void m1()
    {
        var x = 'a' + true;
    }
}

class Init{
    static void main()
    { }
}
