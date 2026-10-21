///[Error:super|10]
// super no puede usarse en el cuerpo de una lambda, tampoco como llamada al constructor del padre

interface Op {
    int aplicar(int n);
}

class Alfa {
    Alfa() {
        Op f = y -> super(y);
    }
}
