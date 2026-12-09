package br.pucminas.matriculas.dto;

import br.pucminas.matriculas.model.Semestre;
import java.time.LocalDateTime;

public record SemestreResponse(String id, String rotulo, LocalDateTime inicioMatriculas, LocalDateTime fimMatriculas, boolean encerrado, boolean matriculasAbertas) {

    public static SemestreResponse de(Semestre s) {
        return new SemestreResponse(s.getId(), s.getRotulo(), s.getInicioMatriculas(), s.getFimMatriculas(),
                s.isEncerrado(), s.estaAberto(LocalDateTime.now()));
    }
}
