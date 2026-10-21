///[Error:(|10]
// la llamada al constructor del padre no puede ser el cuerpo de una lambda

interface Op {
    int aplicar(int n);
}

class Alfa {
    Alfa() {
        Op f = y -> super(y);
    }
}
