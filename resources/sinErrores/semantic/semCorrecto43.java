///[SinErrores]
// Interfaz que redefine con la misma signatura y agrega metodos

interface Figura {
    int area();
}

interface Poligono extends Figura {
    int area();
    int lados();
}
