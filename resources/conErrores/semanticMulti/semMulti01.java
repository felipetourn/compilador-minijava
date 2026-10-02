///[Error:Alfa|8][Error:Alfa|11][Error:Alfa|14]
// Nombres de tipo repetidos: se descartan todas las apariciones, incluida una tercera, y una
// referencia posterior al nombre descartado lo reporta como no declarado

class Alfa {
}

class Alfa {
}

interface Alfa {
}

class Beta extends Alfa {
}
