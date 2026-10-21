///[Error:Nada|9]
// Un metodo con un tipo invalido en el retorno tampoco deriva un error de contrato

interface Iota {
    String m();
}

class Alfa implements Iota {
    Nada m() { return null; }
}
