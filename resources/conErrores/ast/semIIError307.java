///[Error:instanceof|10]
// instanceof entre dos clases propias no relacionadas por herencia - ln: 10
class Alfa { }

class Beta { }

class Gamma {
    boolean m(Alfa a)
    {
        return a instanceof Beta;
    }
}

class Init{
    static void main()
    { }
}
