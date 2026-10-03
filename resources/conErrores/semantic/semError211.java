///[Error:x|9]
// Un atributo publico del ancestro no puede volver a declararse aunque cambie el tipo

class Padre {
    public int x;
}

class Alfa extends Padre {
    String x;
}
