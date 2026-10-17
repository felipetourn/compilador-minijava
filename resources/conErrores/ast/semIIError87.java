///[Error:=|8]
// Asignacion incompatible a un atributo encadenado: boolean no conforma con int - ln: 8
class A1 {
    int x;

    void m1(A1 a)
    {
        a.x = true;
    }
}

class Init{
    static void main()
    { }
}
