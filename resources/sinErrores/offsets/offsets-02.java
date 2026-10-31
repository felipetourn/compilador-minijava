///Alfa.p=1&Alfa.q=2&Alfa=2&Beta.r=3&Beta.q=2&Beta=3&Gamma.s=4&Gamma.q=2&Gamma=4
// Atributos privados: no se heredan pero ocupan lugar en el CIR de las subclases
class Alfa {
    private int p;
    int q;
}

class Beta extends Alfa {
    private int r;
}

class Gamma extends Beta {
    int s;
}

class Init{
    static void main()
    { }
}
