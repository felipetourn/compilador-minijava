///[Error:=|6]
// Una expresion parentizada no es asignable, aunque adentro haya una variable - ln: 6
class A1 {
    void m1(int x)
    {
        (x) = 3;
    }
}

class Init{
    static void main()
    { }
}
