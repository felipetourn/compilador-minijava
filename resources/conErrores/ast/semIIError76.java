///[Error:=|6]
// Una creacion de objeto no es asignable - ln: 6
class A1 {
    void m1()
    {
        new A1() = null;
    }
}

class Init{
    static void main()
    { }
}
