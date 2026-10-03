///[Error:Alfa|4]
// Un ciclo que pasa por implements no es un ciclo de herencia: se reporta el tipo incompatible

interface Iota extends Alfa {
}

class Alfa implements Iota {
}
