///[Error:super|12]
// super no puede usarse en una rama de un ternario en el cuerpo de una lambda

interface Op {
    int aplicar(int n);
}

class Alfa {
    int x;

    void m() {
        Op f = q -> q > 0 ? super.x : 0;
    }
}
