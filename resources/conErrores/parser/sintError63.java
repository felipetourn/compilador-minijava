///[Error:,|4]
// Lambdas: parametros que no son identificadores simples, tipo explicito y cuerpo con llaves
class Clase1 {
    void m() { var a = (x + 1, y) -> x; }
}

class Clase2 {
    void m() { var a = (x, y + 1) -> x; }
}

class Clase3 {
    void m() { var a = (1, y) -> x; }
}

class Clase4 {
    void m() { var a = (int x) -> x; }
}

class Clase5 {
    void m() { var a = (x, y.z) -> x; }
}

class Clase6 {
    void m() { var a = x -> { return x; }; }
}

class Clase7 {
    void m() { var a = (x, y) -> ; }
}

class Clase8 {
    void m() { var a = (x, y); }
}

class Clase9 {
    void m() { var a = (x, ) -> x; }
}
