///[Error:this|8]
// this.x tampoco es valido en un metodo static - ln: 8
class A1 {
    int x;

    static void m1()
    {
        var y = this.x;
    }
}

class Init{
    static void main()
    { }
}
