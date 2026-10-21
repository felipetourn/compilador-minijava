///[Error:Alfa|5][Error:Ii|17][Error:Omega|24]
// Un ciclo se reporta una sola vez, en el primer tipo del ciclo; sus descendientes no se consolidan
// y el analisis sigue con las demas declaraciones

class Alfa extends Beta {
    void m(int x) { }
}

class Beta extends Alfa {
    void m(char x) { }
}

class Gama extends Alfa {
    int m(int x) { return 0; }
}

interface Ii extends Jj {
}

interface Jj extends Ii {
}

class Delta {
    void p(Omega o) { }
}
