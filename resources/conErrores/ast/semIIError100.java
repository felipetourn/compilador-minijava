///[Error:[|6]
// Una referencia de tipo Object no permite indexacion aunque apunte a un arreglo - ln: 6
class A1 {
    void m1(Object o)
    {
        var y = o[0];
    }
}

class Init{
    static void main()
    { }
}
