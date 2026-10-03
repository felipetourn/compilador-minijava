///[Error:U|10]
// El parametro de tipo de una interfaz solo es visible para los padres que lo reciben

interface Base<T> {
}

interface Base2<U> {
}

interface Iota<T> extends Base<String>, Base2<U> {
}
