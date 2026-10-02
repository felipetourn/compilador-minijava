///[SinErrores]
// Jerarquias selladas: permits explicito o implicito, subtipos final, sealed y non-sealed, interfaces
// selladas implementadas y extendidas, tipos genericos sellados y subarboles abiertos debajo de non-sealed

class Beta {
}

sealed class Figura permits Circulo, Cuadrado, Poligono {
}

final class Circulo extends Figura {
}

non-sealed class Cuadrado extends Figura {
}

class Rombo extends Cuadrado {
}

sealed class Poligono extends Figura permits Triangulo {
}

final class Triangulo extends Poligono {
}

sealed interface Forma permits Punto, Linea, Compuesta {
    void dibujar();
}

interface Nombrable {
}

final class Punto implements Forma, Nombrable {
    void dibujar() { }
}

non-sealed class Linea implements Forma {
    void dibujar() { }
}

non-sealed interface Compuesta extends Forma {
}

interface Grupo extends Compuesta {
}

sealed class SinPermits {
}

final class HijaUno extends SinPermits {
}

non-sealed class HijaDos extends SinPermits {
}

sealed class Caja<T> permits CajaBeta, CajaGenerica {
}

final class CajaBeta extends Caja<Beta> {
}

final class CajaGenerica<E> extends Caja<E> {
}
