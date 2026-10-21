///[Error:x|6][Error:m|11][Error:o|19][Error:p|27]
// Errores de miembro y de contrato repartidos en cuatro clases distintas

class Primera {
    int x;
    int x;
}

class Segunda {
    <T> T m(T t) { return null; }
    void m(int n) { }
}

interface Sigma {
    void o();
}

class Tercera implements Sigma {
    int o() { return 0; }
}

class Cuarta {
    void p() { }
}

class Quinta extends Cuarta {
    int p() { return 0; }
}
