///[Error:dar|12]
// Redefinicion por borrado con un retorno distinto de Object

class Beta {
}

class Padre {
    <T> T dar() { }
}

class Hijo extends Padre {
    Beta dar() { }
}
