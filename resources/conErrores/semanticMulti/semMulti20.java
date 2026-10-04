///[Error:Nada|10]
// Un metodo con un tipo invalido no cumple el contrato, pero el error ya se reporto: no se
// deriva de el un segundo "no implementa", que seria falso porque el metodo si esta escrito

interface Iota {
    void m(String s);
}

class Alfa implements Iota {
    void m(Nada s) { }
}
