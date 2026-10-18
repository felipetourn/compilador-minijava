///[Error:s|10]
// Interfaz cuyo unico metodo es toString, como en Java no es funcional - ln: 10
interface SoloTexto {
    String toString();
}

class A1 {
    void m1()
    {
        SoloTexto s = () -> "a";
    }
}

class Init{
    static void main()
    { }
}
