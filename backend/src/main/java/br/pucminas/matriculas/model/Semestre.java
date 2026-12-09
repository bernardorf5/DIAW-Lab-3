package br.pucminas.matriculas.model;

import java.time.LocalDateTime;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("semestres")
public class Semestre {

    @Id
    private String id;
    private String rotulo;
    private LocalDateTime inicioMatriculas;
    private LocalDateTime fimMatriculas;
    private boolean encerrado;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getRotulo() { return rotulo; }
    public void setRotulo(String rotulo) { this.rotulo = rotulo; }

    public LocalDateTime getInicioMatriculas() { return inicioMatriculas; }
    public void setInicioMatriculas(LocalDateTime inicioMatriculas) { this.inicioMatriculas = inicioMatriculas; }

    public LocalDateTime getFimMatriculas() { return fimMatriculas; }
    public void setFimMatriculas(LocalDateTime fimMatriculas) { this.fimMatriculas = fimMatriculas; }

    public boolean isEncerrado() { return encerrado; }
    public void setEncerrado(boolean encerrado) { this.encerrado = encerrado; }

    /** Período de matrículas vigente: não encerrado e dentro da janela de datas. */
    public boolean estaAberto(LocalDateTime agora) {
        return !encerrado && inicioMatriculas != null && fimMatriculas != null
                && !agora.isBefore(inicioMatriculas) && !agora.isAfter(fimMatriculas);
    }

}
