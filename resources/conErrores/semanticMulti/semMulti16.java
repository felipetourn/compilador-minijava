///[Error:m|14][Error:n|15][Error:Otra|22]
// Control de semMulti15: la deduplicacion es por clave y no "solo la primera interfaz", asi que
// con dos claves distintas se reportan los dos contratos incumplidos

interface Uno {
    void m();
}

interface Dos {
    void n();
}

class Alfa implements Uno, Dos {
    private void m() { }
    private void n() { }
}

interface Sigma {
    void o();
}

class Otra implements Sigma {
}
