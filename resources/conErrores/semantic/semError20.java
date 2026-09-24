///[Error:Alfa|7]
// Clase que hereda de un ciclo sin formar parte: se reporta la primera clase del ciclo

class Gama extends Alfa {
}

class Alfa extends Beta {
}

class Beta extends Alfa {
}
