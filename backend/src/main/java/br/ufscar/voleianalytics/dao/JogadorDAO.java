package br.ufscar.voleianalytics.dao;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import br.ufscar.voleianalytics.model.Jogador;
import br.ufscar.voleianalytics.model.PermissaoNegadaException;
import br.ufscar.voleianalytics.model.RecursoNaoEncontradoException;

public interface JogadorDAO extends JpaRepository<Jogador, Long> {

    List<Jogador> findByInstituicaoIdAndAtivoTrueOrderByNumeroCamisa(Long instituicaoId);

    // ---------- J.01: painel do jogador ----------

    Optional<Jogador> findByUsuarioId(Long usuarioId);

    /** J.01: o Jogador vinculado à conta de login do usuário logado (PC-1). */
    default Jogador buscarPorUsuario(Long usuarioId) {
        return findByUsuarioId(usuarioId).orElseThrow(() -> new PermissaoNegadaException(
                "O usuário logado não está vinculado a um jogador do elenco."));
    }

    // ---------- TR.01: cadastro de jogadores ----------

    List<Jogador> findByInstituicaoIdOrderByAtivoDescNumeroCamisaAsc(Long instituicaoId);

    boolean existsByInstituicaoIdAndNumeroCamisaAndAtivoTrue(Long instituicaoId, int numeroCamisa);

    @Query("select case when count(i) > 0 then true else false end from ItemEscalacao i where i.jogador.id = :idJogador")
    boolean estaEmAlgumaEscalacao(@Param("idJogador") Long idJogador);

    /** Nome usado nos diagramas da TR.01: elenco completo (ativos primeiro, depois os desativados). */
    default List<Jogador> listarPorInstituicao(Long idInstituicao) {
        return findByInstituicaoIdOrderByAtivoDescNumeroCamisaAsc(idInstituicao);
    }

    /** TR.01 RN-2: o número da camisa só conflita com jogadores ATIVOS da mesma Instituição. */
    default boolean existeNumeroCamisaAtivo(Long idInstituicao, int numeroCamisa) {
        return existsByInstituicaoIdAndNumeroCamisaAndAtivoTrue(idInstituicao, numeroCamisa);
    }

    default Jogador buscarPorId(Long idJogador) {
        return findById(idJogador).orElseThrow(
                () -> new RecursoNaoEncontradoException("Jogador " + idJogador + " não encontrado."));
    }

    default Jogador salvar(Jogador jogador) {
        return save(jogador);
    }

    default void excluir(Jogador jogador) {
        delete(jogador);
    }
}
