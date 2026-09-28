///[Error:cargar|9]
// Redefinicion con distinto tipo de parametro

class Padre {
    void cargar(int x) { }
}

class Hijo extends Padre {
    void cargar(char x) { }
}
