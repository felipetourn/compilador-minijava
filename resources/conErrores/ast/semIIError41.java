///[Error:++|6]
// El incremento postfijo requiere un operando asignable y (x) no lo es - ln: 6
class A1 {
    void m1(int x)
    {
        var y = (x)++;
    }
}

class Init{
    static void main()
    { }
}
