///[Error:if|6][Error:Fantasma|6]
// Una condicion invalida no impide chequear las ramas
class A1 {
    void m1()
    {
        if (5) { Fantasma x; }
    }
}

class Init{
    static void main()
    { }
}
