///[Error:flag|4]
// Sentencias de control mal formadas
class Clase1 {
    void m() { if flag ; }
}

class Clase2 {
    void m() { if () ; }
}

class Clase3 {
    void m() { while () ; }
}

class Clase4 {
    void m() { if (flag) ; else }
}

class Clase5 {
    void m() { else ; }
}

class Clase6 {
    void m() { return 1 }
}

class Clase7 {
    void m() { while (flag) }
}

class Clase8 {
    void m() { if (flag ; }
}
