///[Error:NoDeclarada|5][Error:Olvidada|8][Error:Final|11]
// Tipos no declarados en encabezados de tres clases distintas: el error de una clase no impide
// controlar la siguiente

class Alfa extends NoDeclarada {
}

interface Iota extends Olvidada {
}

final class Beta implements Final {
}
