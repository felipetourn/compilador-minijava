///[Error:T|8]
// Un parametro de tipo no se hereda: el nieto no puede usar el del padre generico

class Padre<T> {
}

class Alfa extends Padre<String> {
    T valor;
}
