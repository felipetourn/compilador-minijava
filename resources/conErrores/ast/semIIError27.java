///[Error:while|6]
// La condicion de un while debe ser boolean y no hay conversion desde int - ln: 6
class A1 {
    void m1(int x)
    {
        while (x) ;
    }
}

class Init{
    static void main()
    { }
}
