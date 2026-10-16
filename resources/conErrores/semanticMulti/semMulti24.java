///[Error:a|6]
// Un inicializador incompatible no impide declarar los declaradores siguientes
class A1 {
    void m1()
    {
        int a = true, b = 1;
        int d = b;
    }
}

class Init{
    static void main()
    { }
}
