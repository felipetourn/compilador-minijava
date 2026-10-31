///Aa.a1=1&Aa.a2=2&Aa.a3=3&Aa=3&Bb.a4=4&Bb.a5=5&Bb.a1=1&Bb.a3=3&Bb=5
// Atributos de instancia: offsets propios a partir de 1 y heredados con el offset del padre
class Aa {
    int a1;
    int a2;
    String a3;
}

class Bb extends Aa {
    int a4;
    int a5;
}

class Init{
    static void main()
    { }
}
