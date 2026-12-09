package br.pucminas.matriculas.model;

import org.springframework.data.mongodb.core.mapping.Document;

@Document("usuarios")
public class Secretaria extends Usuario {


    public Secretaria() {
        setPerfil(Perfil.SECRETARIA);
    }

}
