///[Error:x|8]
// Las interfaces no declaran atributos - ln: 8
interface I1 { }

class A1 {
    void m1(I1 i)
    {
        var y = i.x;
    }
}

class Init{
    static void main()
    { }
}
