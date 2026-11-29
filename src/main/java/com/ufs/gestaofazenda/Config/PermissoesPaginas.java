package com.ufs.gestaofazenda.Config;

import com.ufs.gestaofazenda.Entity.Perfil;
import java.util.*;

/** Matriz de acesso das páginas estáticas. Os serviços continuam responsáveis pela autorização dos dados. */
public final class PermissoesPaginas {
    private PermissoesPaginas() {}
    private static final Set<String> PROPRIETARIO=Set.of(
            "/fazendaweb/cadastroGerais/cadastrarPropriedade.html",
            "/fazendaweb/cadastroGerais/cadastrarCargo.html",
            "/fazendaweb/agricultura/custoSafra.html",
            "/fazendaweb/pecuria/custoLote.html",
            "/fazendaweb/pessoaTarefa/custoTarefa.html",
            "/fazendaweb/financeiro/financeiro.html",
            "/fazendaweb/financeiro/registrarRefeita.html",
            "/fazendaweb/financeiro/registrarDespesa.html",
            "/fazendaweb/financeiro/registrarLiquidacao.html",
            "/fazendaweb/financeiro/fluxoCaixa.html",
            "/fazendaweb/relatorioAlerta/custos.html",
            "/fazendaweb/relatorioAlerta/produtividade.html",
            "/fazendaweb/relatorioAlerta/gerencial.html",
            "/fazendaweb/acessoSeguranca/cadastrarUsuario.html",
            "/fazendaweb/acessoSeguranca/meuPerfil.html",
            "/fazendaweb/acessoSeguranca/destivaUsuario.html",
            "/fazendaweb/acessoSeguranca/auditoria.html",
            "/fazendaweb/acessoSeguranca/excluirCadastro.html");
    private static final Set<String> GESTAO=Set.of(
            "/fazendaweb/cadastroGerais/cadastroGerais.html",
            "/fazendaweb/cadastroGerais/cadastrarFuncionanrio.html",
            "/fazendaweb/agricultura/agricultura.html",
            "/fazendaweb/agricultura/cadastrarTalhao.html",
            "/fazendaweb/agricultura/colheita.html",
            "/fazendaweb/agricultura/cicloCultivo.html",
            "/fazendaweb/agricultura/planejaSafra.html",
            "/fazendaweb/agricultura/manejoLavoura.html",
            "/fazendaweb/pecuria/cadastrarAnimal.html",
            "/fazendaweb/pecuria/cadastrarLote.html",
            "/fazendaweb/pecuria/cadastrarPastagem.html",
            "/fazendaweb/pecuria/movimentaPastagem.html",
            "/fazendaweb/pecuria/transferirAnimal.html",
            "/fazendaweb/sanidadeAnimal/agendarAcao.html",
            "/fazendaweb/sanidadeAnimal/calendarioSanitario.html",
            "/fazendaweb/estoqueCompra/cadastrarItem.html",
            "/fazendaweb/estoqueCompra/cadastrarFornecedor.html",
            "/fazendaweb/estoqueCompra/compraRecebida.html",
            "/fazendaweb/estoqueCompra/movimentacaoEstoque.html",
            "/fazendaweb/pessoaTarefa/atribuirTarefa.html",
            "/fazendaweb/maquinarioFrota/cadastrarMaquinario.html",
            "/fazendaweb/maquinarioFrota/registraManutencao.html",
            "/fazendaweb/maquinarioFrota/planejaManutencao.html",
            "/fazendaweb/relatorioAlerta/relatorioAlerta.html",
            "/fazendaweb/relatorioAlerta/centralAlertas.html",
            "/fazendaweb/relatorioAlerta/configAlertas.html",
            "/fazendaweb/relatorioAlerta/resumo.html",
            "/fazendaweb/relatorioAlerta/pedidos.html",
            "/fazendaweb/operacoes-implementadas.html");
    private static final Set<String> EXECUCAO=Set.of(
            "/fazendaweb/pessoaTarefa/registrarExecucao.html");
    public static Set<String> bloqueadas(Perfil perfil) {
        Set<String> paginas=new HashSet<>();
        if(perfil!=Perfil.PROPRIETARIO)paginas.addAll(PROPRIETARIO);
        if(perfil==Perfil.OPERADOR)paginas.addAll(GESTAO);
        if(perfil==Perfil.GERENTE_CAMPO)paginas.addAll(EXECUCAO);
        return paginas;
    }
    public static boolean permitida(String path,Perfil perfil){return !bloqueadas(perfil).contains(path);}
}
