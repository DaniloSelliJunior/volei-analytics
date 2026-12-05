package br.ufscar.voleianalytics.dao;

import org.springframework.data.jpa.repository.JpaRepository;

import br.ufscar.voleianalytics.model.LogSistema;
import br.ufscar.voleianalytics.model.TipoLog;
import br.ufscar.voleianalytics.model.Usuario;

public interface LogSistemaDAO extends JpaRepository<LogSistema, Long> {

    default LogSistema registrar(TipoLog tipo, Usuario usuario, String acao, String descricao) {
        return save(new LogSistema(tipo, usuario, acao, descricao));
    }
}
