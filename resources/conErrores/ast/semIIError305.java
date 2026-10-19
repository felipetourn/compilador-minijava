///[Error:instanceof|10]
// instanceof con una llamada a un metodo void a la izquierda - ln: 10
class Alfa {
    void v()
    {
    }

    boolean m()
    {
        return v() instanceof Alfa;
    }
}

class Init{
    static void main()
    { }
}
