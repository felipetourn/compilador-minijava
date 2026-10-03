///[Error:Alfa|5][Error:Xi|11][Error:Gamma|21]
// Dos ciclos de herencia independientes y un error de contrato: cada ciclo se reporta una sola
// vez, en el primer tipo declarado

class Alfa extends Beta {
}

class Beta extends Alfa {
}

interface Xi extends Psi {
}

interface Psi extends Xi {
}

interface Sigma {
    void m();
}

class Gamma implements Sigma {
}
