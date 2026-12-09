package br.pucminas.matriculas.model;

import org.springframework.data.mongodb.core.mapping.Document;

@Document("usuarios")
public class Aluno extends Usuario {

    private String registroAcademico;
    private String cursoId;

    public Aluno() {
        setPerfil(Perfil.ALUNO);
    }

    public String getRegistroAcademico() { return registroAcademico; }
    public void setRegistroAcademico(String registroAcademico) { this.registroAcademico = registroAcademico; }

    public String getCursoId() { return cursoId; }
    public void setCursoId(String cursoId) { this.cursoId = cursoId; }

}
