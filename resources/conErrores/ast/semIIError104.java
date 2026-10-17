///[Error:=|6]
// Asignacion incompatible a un componente: int no conforma con String - ln: 6
class A1 {
    void m1(String[] t)
    {
        t[0] = 1;
    }
}

class Init{
    static void main()
    { }
}
