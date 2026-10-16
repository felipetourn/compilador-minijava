///[Error:b|6]
// Inicializacion incompatible: una superclase no conforma con su subclase - ln: 6
class A1 {
    void m1(A1 a)
    {
        B2 b = a;
    }
}

class B2 extends A1 {
}

class Init{
    static void main()
    { }
}
