///[Error:for|6]
// Foreach sobre una llamada void - ln: 6
class A1 {
    void m1()
    {
        for (var x : m1()) { }
    }
}

class Init{
    static void main()
    { }
}
