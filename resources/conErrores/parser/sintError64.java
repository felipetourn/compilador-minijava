///[Error:)|4]
// For: var sin inicializador, varias sentencias por separador, iterador vacio
class Clase1 {
    void m() { for (var x) ; }
}

class Clase2 {
    void m() { for (int i = 0, j = 0; flag;) ; }
}

class Clase3 {
    void m() { for (;; i++, j++) ; }
}

class Clase4 {
    void m() { for (; a, b;) ; }
}

class Clase5 {
    void m() { for (var x : ) ; }
}

class Clase6 {
    void m() { for (int x : lista;) ; }
}

class Clase7 {
    void m() { for (int i = 0 i < 3; i++) ; }
}

class Clase8 {
    void m() { for ;; ; }
}

class Clase9 {
    void m() { for (var i = 0;) ; }
}
