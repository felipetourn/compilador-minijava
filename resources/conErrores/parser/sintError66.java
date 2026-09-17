///[Error:,|3]
// Genericidad: mas de un parametro de tipo, diamante fuera de instanciacion
class Clase1<T, U> {
    int a;
}

class Clase2 {
    void diamanteEnDeclaracion() {
        Lista<> a;
    }
    void dosArgumentosEnInstanciacion() {
        var a = new Caja<T, U>();
    }
    void genericoSinCerrar() {
        Lista<Persona a;
    }
    void genericoVacioEnTipo() {
        Lista<Lista<>> a;
    }
    void genericoEnMetodoEstatico() {
        var a = Fabrica<Persona>.crear();
    }
}

class Clase3<> {
    int b;
}

interface Inter1<T, U> {
    int m();
}


class Clase4 {
    void m() { var a = new Lista<>[3]; }
}

class Clase5 {
    void m() { var a = new Lista<>[]{null}; }
}


class Clase6 {
    void m() { Fabrica<T>.crear(); }
}

class Clase7 {
    void m() { for (Fabrica<T>.crear(); flag;) ; }
}