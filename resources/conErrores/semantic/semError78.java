///[Error:x|12]
// Atributo con el mismo nombre que uno del abuelo

class Abuelo {
    int x;
}

class Padre extends Abuelo {
}

class Hijo extends Padre {
    char x;
}
