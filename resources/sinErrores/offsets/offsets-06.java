///Alfa.uno/0=1&Alfa.uno/1=2&Alfa#=3&Beta.toString/0=0&Beta.uno/1=2&Beta.oculto/0=3&Beta.dos/0=4&Beta#=5&Gamma.uno/0=1&Gamma.dos/0=4&Gamma.tres/0=5&Gamma#=6
// Metodos en la VT: estaticos y privados sin entrada, metodo con la clave de un privado del padre como nuevo, sobrecarga por aridad, toString redefinido y tres niveles
class Alfa {
    static void estatico()
    { }

    private void oculto()
    { }

    void uno()
    { }

    void uno(int x)
    { }
}

class Beta extends Alfa {
    String toString()
    {
        return "beta";
    }

    void oculto()
    { }

    void dos()
    { }

    static void otroEstatico()
    { }
}

class Gamma extends Beta {
    void dos()
    { }

    void tres()
    { }

    void uno()
    { }
}

class Init{
    static void main()
    { }
}
