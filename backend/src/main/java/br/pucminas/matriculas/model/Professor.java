package br.pucminas.matriculas.model;

import org.springframework.data.mongodb.core.mapping.Document;

@Document("usuarios")
public class Professor extends Usuario {

    private String departamento;

    public Professor() {
        setPerfil(Perfil.PROFESSOR);
    }

    public String getDepartamento() { return departamento; }
    public void setDepartamento(String departamento) { this.departamento = departamento; }

}
