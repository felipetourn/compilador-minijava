///[Error:instanceof|8]
// instanceof entre clases no relacionadas: String y una clase propia - ln: 8
class Alfa { }

class Beta {
    boolean m(String s)
    {
        return s instanceof Alfa;
    }
}

class Init{
    static void main()
    { }
}
