///[Error:==|6]
// Igualdad entre referencias que no conforman en ninguna direccion - ln: 6
class A1 {
    void m1(A1 a, C3 c)
    {
        var b = a == c;
    }
}

class C3 {
}

class Init{
    static void main()
    { }
}
