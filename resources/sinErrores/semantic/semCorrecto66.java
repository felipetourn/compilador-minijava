///[SinErrores]
// Redefinicion en cadena: cada nivel redefine lo que hereda, los metodos del ancestro se acumulan
// y las sobrecargas por aridad siguen disponibles

class Abuelo {
    void m() { }
    void m(int a) { }
    int n() { }
    static void s() { }
}

class Padre extends Abuelo {
    void m() { }
    int n() { }
    void o() { }
}

class Nieto extends Padre {
    void m(int a) { }
    void o() { }
    void p() { }
}

class Bisnieto extends Nieto {
    int n() { }
    void m() { }
}

class Util extends Bisnieto {
    static void s(int a) { }
}
