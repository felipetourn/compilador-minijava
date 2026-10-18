///[Error:?|6]
// Ternario anidado sin lambdas conserva la regla de hermanos aunque haya tipo destino - ln: 6
class A1 {
    void m1(boolean c)
    {
        A1 a = c ? new B1() : c ? new C1() : null;
    }
}

class B1 extends A1 { }

class C1 extends A1 { }

class Init{
    static void main()
    { }
}
