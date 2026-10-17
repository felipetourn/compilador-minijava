///[Error:=|6]
// length es de solo lectura - ln: 6
class A1 {
    void m1(int[] v)
    {
        v.length = 3;
    }
}

class Init{
    static void main()
    { }
}
