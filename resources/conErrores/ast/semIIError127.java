///[Error:?|6]
// null no conforma con int, asi que las ramas no tienen tipo comun - ln: 6
class A1 {
    void m1(boolean b)
    {
        var y = b ? 1 : null;
    }
}

class Init{
    static void main()
    { }
}
