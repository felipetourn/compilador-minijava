///[Error:x|6][Error:m2|11][Error:return|18]
// Errores en un constructor, en otro metodo de la misma clase y en un metodo de otra clase
class A1 {
    A1()
    {
        int x = "a";
    }

    void m1()
    {
        m2();
    }
}

class B1 {
    void m1()
    {
        return 1;
    }
}

class Init{
    static void main()
    { }
}
