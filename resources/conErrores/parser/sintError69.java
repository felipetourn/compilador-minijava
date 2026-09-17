///[Error:++|4]
// Operadores: prefijos inexistentes, ternario incompleto, operandos faltantes
class Clase1 {
    void m() { ++i; }
}

class Clase2 {
    void m() { --i; }
}

class Clase3 {
    void m() { a = b ? c; }
}

class Clase4 {
    void m() { a = ? b : c; }
}

class Clase5 {
    void m() { a = ; }
}

class Clase6 {
    void m() { x ++ ++; }
}

class Clase7 {
    void m() { a = b + ; }
}

class Clase8 {
    void m() { a = * b; }
}

class Clase9 {
    void m() { a = b ? c : ; }
}
