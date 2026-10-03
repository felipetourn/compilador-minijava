///[Error:m|10]
// El tipo base de un arreglo se instancia al heredar: el ancestro declara T[] y el descendiente
// declara Object[]

class Base<T> {
    T[] m() { }
}

class Alfa extends Base<String> {
    Object[] m() { }
}
