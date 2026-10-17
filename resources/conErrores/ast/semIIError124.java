///[Error:?|6]
// Decision propia: dos hermanos sin conformidad directa no tienen tipo comun (Java calcularia A1) - ln: 6
class A1 {
    void m1(boolean b)
    {
        var y = b ? new B1() : new C1();
    }
}

class B1 extends A1 { }

class C1 extends A1 { }

class Init{
    static void main()
    { }
}
