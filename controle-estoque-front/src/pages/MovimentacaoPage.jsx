import { useEffect, useState } from "react";
import api from "../api/api";
import "../styles/movimentacao.css";

function MovimentacaoPage() {
  const [produtos, setProdutos] = useState([]);
  const [movimentacoes, setMovimentacoes] = useState([]);

  const [produtoId, setProdutoId] = useState("");
  const [tipoMovimentacao, setTipoMovimentacao] = useState("ENTRADA");
  const [quantidade, setQuantidade] = useState("");
  const [observacao, setObservacao] = useState("");

  const [editandoId, setEditandoId] = useState(null);
  const [observacaoEditada, setObservacaoEditada] = useState("");

  const [mensagem, setMensagem] = useState("");
  const [tipoMensagem, setTipoMensagem] = useState("");

  useEffect(() => {
    buscarProdutos();
    buscarMovimentacoes();
  }, []);

  function buscarProdutos() {
    api.get("/produtos")
      .then(res => setProdutos(res.data))
      .catch(err => console.error("Erro ao buscar produtos:", err));
  }

  function buscarMovimentacoes() {
  api.get("/movimentacao")
    .then(res => {
      console.log("Movimentações:", res.data);
      setMovimentacoes(res.data);
    })
    .catch(err => console.error("Erro ao buscar movimentações:", err));
}

  function limparFormulario() {
    setProdutoId("");
    setTipoMovimentacao("ENTRADA");
    setQuantidade("");
    setObservacao("");
  }

  function mostrarMensagem(texto, tipo) {
    setMensagem(texto);
    setTipoMensagem(tipo);

    setTimeout(() => {
      setMensagem("");
      setTipoMensagem("");
    }, 3000);
  }

  function realizarMovimentacao(e) {
    e.preventDefault();

    const produtoSelecionado = produtos.find(
      produto => produto.id === Number(produtoId)
    );

    if (!produtoSelecionado) {
      mostrarMensagem("Selecione um produto.", "erro");
      return;
    }

    if (!quantidade || Number(quantidade) <= 0) {
      mostrarMensagem("Informe uma quantidade maior que zero.", "erro");
      return;
    }

    if (
      tipoMovimentacao === "SAIDA" &&
      Number(quantidade) > produtoSelecionado.quantidade
    ) {
      mostrarMensagem("Estoque insuficiente para essa saída.", "erro");
      return;
    }

    const movimentacao = {
      produtoId: Number(produtoId),
      tipoMovimentacao,
      quantidade: Number(quantidade),
      observacao
    };

    api.post("/movimentacao", movimentacao)
      .then(() => {
        limparFormulario();
        buscarProdutos();
        buscarMovimentacoes();
        mostrarMensagem("Movimentação realizada com sucesso!", "sucesso");
      })
      .catch(err => {
        console.error("Erro ao realizar movimentação:", err);
        mostrarMensagem(
          err.response?.data?.erro || "Erro ao realizar movimentação.",
          "erro"
        );
      });
  }

  function carregarParaEditar(movimentacao) {
    setEditandoId(movimentacao.id);
    setObservacaoEditada(movimentacao.observacao || "");
  }

  function cancelarEdicao() {
    setEditandoId(null);
    setObservacaoEditada("");
  }

  function atualizarObservacao(id) {
  if (!observacaoEditada.trim()) {
    mostrarMensagem("A observação não pode ficar em branco.", "erro");
    return;
  }

  const dto = {
    observacao: observacaoEditada.trim()
  };

  api.put(`/movimentacao/${id}`, dto)
    .then(() => {
      cancelarEdicao();
      buscarMovimentacoes();
      mostrarMensagem("Observação atualizada com sucesso!", "sucesso");
    })
    .catch(err => {
      console.error("Erro ao atualizar observação:", err);
      mostrarMensagem(
        err.response?.data?.erro || "Erro ao atualizar observação.",
        "erro"
      );
    });
}

  return (
    <div className="page-container">    

      {mensagem && (
        <div className={`mensagem ${tipoMensagem}`}>
          {mensagem}
        </div>
      )}

      <div className="card">
        <h2>Nova movimentação</h2>

        <form onSubmit={realizarMovimentacao}>
          <select
            value={produtoId}
            onChange={(e) => setProdutoId(e.target.value)}
          >
            <option value="">Selecione o produto</option>

            {produtos.map(produto => (
              <option key={produto.id} value={produto.id}>
                {produto.nome} - Estoque: {produto.quantidade}
              </option>
            ))}
          </select>

          <select
            value={tipoMovimentacao}
            onChange={(e) => setTipoMovimentacao(e.target.value)}
          >
            <option value="ENTRADA">Entrada</option>
            <option value="SAIDA">Saída</option>
          </select>

          <input
            type="number"
            placeholder="Quantidade"
            value={quantidade}
            onChange={(e) => setQuantidade(e.target.value)}
          />

          <input
            type="text"
            placeholder="Observação"
            value={observacao}
            onChange={(e) => setObservacao(e.target.value)}
          />

          <button type="submit">Movimentar</button>
        </form>
      </div>

      <div className="card">
        <h2>Histórico de movimentações</h2>

        <table>
          <thead>
            <tr>
              <th>ID</th>
              <th>Produto</th>
              <th>Tipo</th>
              <th>Quantidade</th>
              <th>Observação</th>
              <th>Usuário</th>
              <th>Data </th>
              <th>Ações</th>
            </tr>
          </thead>

         <tbody>
  {movimentacoes.map(movimentacao => (
    <tr key={movimentacao.id}>
      <td>{movimentacao.id}</td>

      <td>{movimentacao.nomeProduto}</td>

      <td>
        <span className={`badge ${movimentacao.tipoMovimentacao.toLowerCase()}`}>
          {movimentacao.tipoMovimentacao}
        </span>
      </td>

      <td>{movimentacao.quantidade}</td>

      <td>
        {editandoId === movimentacao.id ? (
          <input
            type="text"
            value={observacaoEditada}
            onChange={(e) => setObservacaoEditada(e.target.value)}
          />
        ) : (
          movimentacao.observacao
        )}
      </td>

      <td>{movimentacao.nomeUsuario}</td>

      <td>{movimentacao.dataMovimentacao}</td>

      <td className="acoes">
        {editandoId === movimentacao.id ? (
          <>
            <button onClick={() => atualizarObservacao(movimentacao.id)}>
              Salvar
            </button>

            <button
              type="button"
              className="btn-cancelar"
              onClick={cancelarEdicao}
            >
              Cancelar
            </button>
          </>
        ) : (
          <button onClick={() => carregarParaEditar(movimentacao)}>
            Editar
          </button>
        )}
      </td>
    </tr>
  ))}
</tbody>
        </table>
      </div>
    </div>
  );
}

export default MovimentacaoPage;