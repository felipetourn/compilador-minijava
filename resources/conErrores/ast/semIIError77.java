///[Error:z|8]
// La clase del receptor no declara el atributo z - ln: 8
class A1 {
    int x;

    void m1(A1 a)
    {
        var y = a.z;
    }
}

class Init{
    static void main()
    { }
}
