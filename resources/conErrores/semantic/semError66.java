///[Error:valor|9]
// Redefinicion con distinto tipo de retorno

class Padre {
    int valor() { }
}

class Hijo extends Padre {
    char valor() { }
}
