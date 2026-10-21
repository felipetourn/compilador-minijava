///[Error:+|6]
// La concatenacion solo admite String, int y char: boolean no se concatena - ln: 6
class A1 {
    void m1()
    {
        var x = "hola" + true;
    }
}

class Init{
    static void main()
    { }
}
