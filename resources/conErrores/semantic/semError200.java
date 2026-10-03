///[Error:valor|12]
// El argumento generico se propaga hasta el nieto: alla ya no existe ningun parametro de tipo

class Padre<T> {
    T valor() { }
}

class Alfa extends Padre<String> {
}

class Hijo extends Alfa {
    Object valor() { }
}
