///[Error:[|6]
// Un primitivo no puede indexarse - ln: 6
class A1 {
    void m1(int n)
    {
        var y = n[0];
    }
}

class Init{
    static void main()
    { }
}
