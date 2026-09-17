///[Error:->|4]
// Tokens sueltos y operadores fuera de lugar
class Clase1 {
    void m() { -> x; }
}

class Clase2 {
    void m() { ? a : b; }
}

class Clase3 {
    void m() { : a; }
}

class Clase4 {
    void m() { ++ ; }
}

class Clase5 {
    void m() { a . ; }
}

class Clase6 {
    void m() { a [ ] ; }
}

class Clase7 {
    void m() { , ; }
}

class Clase8 {
    void m() { = a; }
}
