///[Error:i|6]
// La variable declarada en el for no puede redeclarar un parametro - ln: 6
class A1 {
    void m1(int i)
    {
        for (int i = 0; i < 3; i++) { }
    }

    void m2() { }
}

class Init{
    static void main()
    { }
}
