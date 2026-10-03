///[Error:mezclar|9]
// Un metodo generico del ancestro no se puede reimplementar con el parametro de tipo de la clase

class Padre<T> {
    <U> U mezclar(U u, T t) { }
}

class Alfa extends Padre<String> {
    String mezclar(String s, String t) { }
}
