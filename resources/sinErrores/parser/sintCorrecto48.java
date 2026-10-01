///[SinErrores]
// Herencia multiple: listas de interfaces en implements de clases y en extends de interfaces
interface Ii<T> {
}

interface Jj<T> {
}

interface Kk {
}

class Cc {
}

class Dd<T> {
}

class Ee {
}

class Oo {
}

class Aa implements Ii, Jj {
}

class Bb implements Ii<Cc>, Jj<Dd<Ee>>, Kk {
}

interface Ll<T> extends Ii, Jj<T> {
}

interface Mm extends Ii {
}

class Nn extends Oo {
}
