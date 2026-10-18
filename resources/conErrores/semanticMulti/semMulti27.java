///[Error:=|6][Error:y|7][Error:if|8][Error:return|9]
// Errores en sentencias sucesivas del mismo metodo: asignacion incompatible, variable no declarada, condicion no boolean y return incompatible
class A1 {
    int m1(int x)
    {
        x = true;
        y = 3;
        if (x) { }
        return "a";
    }
}

class Init{
    static void main()
    { }
}
