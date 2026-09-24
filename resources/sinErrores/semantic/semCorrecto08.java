///[SinErrores]
// Cadena larga de herencia sin ciclos

class Alfa extends Beta {
}

class Beta extends Gama {
}

class Gama {
}

class Delta extends Alfa {
}
