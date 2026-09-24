///[Error:Nada|4]
// Error de ancestro antes que el ciclo: se reporta el primero en orden de declaracion

class Alfa extends Nada {
}

class Beta extends Gama {
}

class Gama extends Beta {
}
