///[Error:super|12]
// super no puede usarse en el cuerpo de una lambda, igual que this

interface Op {
    int aplicar(int n);
}

class Alfa {
    int x;

    void m() {
        Op f = q -> super.x;
    }
}
