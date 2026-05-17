import { useEffect, useState } from "react";
import api from "../api/api";
import "../styles/dashboard.css";

function DashboardPage() {
  const [produtos, setProdutos] = useState([]);
  const [movimentacoes, setMovimentacoes] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    Promise.all([buscarProdutos(), buscarMovimentacoes()])
      .finally(() => setLoading(false));
  }, []);

  function buscarProdutos() {
    return api.get("/produtos")
      .then(res => setProdutos(res.data))
      .catch(err => console.error("Erro ao buscar produtos:", err));
  }

  function buscarMovimentacoes() {
    return api.get("/movimentacao")
      .then(res => setMovimentacoes(res.data))
      .catch(err => console.error("Erro ao buscar movimentações:", err));
  }

  function formatarData(data) {
    if (!data) {
    return "Data não informada";
    }

  return data;
  }

  // 📊 cálculos
  const totalProdutos = produtos.length;

  const quantidadeEstoque = produtos.reduce((total, produto) => {
    return total + produto.quantidade;
  }, 0);

  const totalEntradas = movimentacoes.filter(
    mov => mov.tipoMovimentacao === "ENTRADA"
  ).length;

  const totalSaidas = movimentacoes.filter(
    mov => mov.tipoMovimentacao === "SAIDA"
  ).length;

  // 🔥 ordenação correta + últimos 5
  const ultimasMovimentacoes = [...movimentacoes]
    .sort((a, b) => new Date(b.dataMovimentacao) - new Date(a.dataMovimentacao))
    .slice(0, 5);

  return (
    <div className="dashboard-container">
      <h1>Dashboard</h1>

      {loading ? (
        <p className="loading">Carregando dados...</p>
      ) : (
        <>
          {/* CARDS */}
          <div className="dashboard-cards">
            <div className="dashboard-card">
              <span>Total de Produtos</span>
              <strong>{totalProdutos}</strong>
              <p>produtos cadastrados</p>
            </div>

            <div className="dashboard-card">
              <span>Quantidade em Estoque</span>
              <strong>{quantidadeEstoque}</strong>
              <p>unidades em estoque</p>
            </div>

            <div className="dashboard-card">
              <span>Total de Entradas</span>
              <strong>{totalEntradas}</strong>
              <p>movimentações de entrada</p>
            </div>

            <div className="dashboard-card">
              <span>Total de Saídas</span>
              <strong>{totalSaidas}</strong>
              <p>movimentações de saída</p>
            </div>
          </div>

          {/* TABELA */}
          <div className="dashboard-table-card">
            <h2>Últimas movimentações</h2>

            {ultimasMovimentacoes.length === 0 ? (
              <p className="sem-dados">
                Nenhuma movimentação encontrada.
              </p>
            ) : (
              <table>
                <thead>
                  <tr>
                    <th>Data</th>
                    <th>Produto</th>
                    <th>Tipo</th>
                    <th>Quantidade</th>
                    <th>Observação</th>
                  </tr>
                </thead>

                <tbody>
                  {ultimasMovimentacoes.map(mov => (
                    <tr key={mov.id}>
                      <td>{formatarData(mov.dataMovimentacao)}</td>
                      <td>{mov.nomeProduto}</td>

                      <td>
                        <span className={`badge ${mov.tipoMovimentacao.toLowerCase()}`}>
                          {mov.tipoMovimentacao}
                        </span>
                      </td>

                      <td>{mov.quantidade}</td>
                      <td>{mov.observacao}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            )}
          </div>
        </>
      )}
    </div>
  );
}

export default DashboardPage;