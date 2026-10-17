// Literales de cadena: tipo String en declaraciones, var, asignaciones, conformidad con Object y comparaciones
class A1 {
    void m1(Object o)
    {
        String s = "hola";
        var t = "chau";
        s = t;
        o = "mundo";
        boolean b = s == "hola";
        s = null;
    }
}

class Init{
    static void main()
    { }
}
