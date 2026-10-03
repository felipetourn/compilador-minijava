///[Error:m|9]
// La instanciacion tambien alcanza a los parametros formales

class Base<T> {
    void m(T t) { }
}

class Alfa extends Base<String> {
    void m(Object o) { }
}
