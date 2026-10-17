///[Error:?|10]
// Las ramas del ternario no pueden ser void - ln: 10
class A1 {
    void m2()
    {
    }

    void m1(boolean b)
    {
        var y = b ? m2() : m2();
    }
}

class Init{
    static void main()
    { }
}
