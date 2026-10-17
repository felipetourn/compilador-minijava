///[Error:size|6]
// Los arreglos solo disponen de toString() como metodo - ln: 6
class A1 {
    void m1(int[] v)
    {
        var s = v.size();
    }
}

class Init{
    static void main()
    { }
}
