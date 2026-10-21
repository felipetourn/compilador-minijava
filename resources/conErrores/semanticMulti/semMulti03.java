///[Error:x|6][Error:x|7][Error:m|9][Error:Alfa|11]
// Miembros repetidos: se descartan todas las apariciones, por lo que la subclase no los hereda

class Alfa {
    int x;
    int x;
    char x;
    void m() { }
    void m() { }
    Alfa(int a) { }
    Alfa(char b) { }
}

class Beta extends Alfa {
    char m() { return 'a'; }
    boolean x;
}
