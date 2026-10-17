///[Error:a|8]
// Un acceso a atributo no es valido como sentencia - ln: 8
class A1 {
    int x;

    void m1(A1 a)
    {
        a.x;
    }
}

class Init{
    static void main()
    { }
}
