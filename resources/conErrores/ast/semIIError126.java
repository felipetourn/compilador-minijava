///[Error:y|6]
// Un ternario con null en ambas ramas tiene tipo null y no permite inferir el tipo de var - ln: 6
class A1 {
    void m1(boolean b)
    {
        var y = b ? null : null;
    }
}

class Init{
    static void main()
    { }
}
