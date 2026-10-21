///[Error:Repetido|14][Error:Repetido|19][Error:m|26]
// Nombres repetidos y contratos incumplidos en el mismo archivo: el tipo repetido se descarta
// y toda referencia posterior ya no resuelve, mientras el contrato se sigue Controlando

interface Iota {
    void m();
    void n();
}

class Repetido {
    void m() { }
}

class Repetido {
    void m(int n) { }
    void m() { }
}

class Heredera extends Repetido {
}

class Hija extends Heredera {
}

class Otra implements Iota {
    int m() { return 0; }
    void n() { }
}
