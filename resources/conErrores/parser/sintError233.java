///[Error:super|12]
// super no puede usarse entre parentesis en el cuerpo de una lambda

interface Op {
    int aplicar(int n);
}

class Alfa {
    int x;

    void m() {
        Op f = q -> (super.x);
    }
}
