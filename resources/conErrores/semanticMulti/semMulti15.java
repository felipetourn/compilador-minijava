///[Error:x|16][Error:m|14][Error:o|24]
// El metodo que no se cumple se reporta una sola vez aunque lo pidan dos interfaces, y el analisis
// sigue con el resto de los miembros y con la siguiente declaracion

interface Uno {
    void m();
}

interface Dos {
    void m();
}

class Alfa implements Uno, Dos {
    private void m() { }
    int x;
    int x;
}

interface Sigma {
    void o();
}

class Otra implements Sigma {
    private void o() { }
}
