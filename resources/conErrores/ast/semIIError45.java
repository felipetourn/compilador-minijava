///[Error:this|6]
// Los parentesis no hacen valido un this en un metodo estatico - ln: 6
class A1 {
    static void m1()
    {
        var x = (this);
    }
}

class Init{
    static void main()
    { }
}
