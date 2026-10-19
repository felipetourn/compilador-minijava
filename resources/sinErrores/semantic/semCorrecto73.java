///[SinErrores]
// Herencia generica encadenada con tipos concretos

class Alfa extends Beta<String> {
}

class Beta<T> extends Gama<T> {
}

class Gama<T> {
}
