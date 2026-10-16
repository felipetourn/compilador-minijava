///[Error:=|6]
// Una interfaz no conforma con una clase que la implementa - ln: 6
class A1 implements I1 {
    void m1(I1 i, A1 a)
    {
        a = i;
    }
}

interface I1 {
}

class Init{
    static void main()
    { }
}
