///[Error:for|6]
// Foreach sobre una clase que no conforma con MiniIterable - ln: 6
class A1 {
    void m1(A1 a)
    {
        for (var x : a) { }
    }
}

class Init{
    static void main()
    { }
}
