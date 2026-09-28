///[Error:area|9]
// Interfaz que redefine con otra signatura un metodo de la interfaz que extiende

interface Figura {
    int area();
}

interface Poligono extends Figura {
    char area();
}
