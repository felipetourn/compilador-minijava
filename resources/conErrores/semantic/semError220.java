///[Error:m|12]
// El contrato puede venir de una interfaz padre: un private local tampoco lo implementa

interface Base {
    void m();
}

interface Iota extends Base {
}

class Alfa implements Iota {
    private void m() { }
}
