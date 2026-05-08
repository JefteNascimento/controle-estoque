import { BrowserRouter, Routes, Route, NavLink, Navigate, useNavigate, useLocation } from "react-router-dom";
import ProdutoPage from "./pages/ProdutoPage";
import MovimentacaoPage from "./pages/MovimentacaoPage";
import UsuarioPage from "./pages/UsuarioPage";
import LoginPage from "./pages/LoginPage";
import DashboardPage from "./pages/DashboardPage";
import "./styles/navbar.css";

function Layout() {
  const navigate = useNavigate();
  const location = useLocation();

  const token = localStorage.getItem("token");
  const nome = localStorage.getItem("nome");

  function logout() {
    localStorage.clear();
    navigate("/login");
  }

  const estaNoLogin = location.pathname === "/login";

  const perfil = localStorage.getItem("perfil");

  return (
    <>
      {!estaNoLogin && token && (
        <nav className="navbar">
          <div className="navbar-left">
            Controle de Estoque
          </div>          
          <div className="navbar-center">
            <NavLink to="/dashboard" className="nav-link">
              Dashboard
            </NavLink>
           {perfil === "ADMIN" && (
            <NavLink to="/produtos" className="nav-link">
             Produtos
            </NavLink>
            )}
            <NavLink to="/movimentacoes" className="nav-link">
              Movimentações
            </NavLink>

           {perfil === "ADMIN" && (
            <NavLink to="/usuarios" className="nav-link">
              Usuários
            </NavLink>
            )}
          </div>

          <div className="navbar-right">
            <span className="usuario-logado">{nome}</span>

            <button className="btn-logout" onClick={logout}>
              Sair
            </button>
          </div>
        </nav>
      )}

      <Routes>
        <Route path="/login" element={<LoginPage />} />
        <Route
          path="/dashboard"
          element={token ? <DashboardPage /> : <Navigate to="/login" />}
        />
       <Route
         path="/produtos"
         element={token && perfil === "ADMIN" ? <ProdutoPage /> : <Navigate to="/movimentacoes" />}
        />

      <Route
        path="/usuarios"
        element={token && perfil === "ADMIN" ? <UsuarioPage /> : <Navigate to="/movimentacoes" />}
      />

      <Route
        path="/movimentacoes"
        element={token ? <MovimentacaoPage /> : <Navigate to="/login" />}
      />
        <Route
          path="*"
          element={<Navigate to={token ? "/produtos" : "/login"} />}
        />
      </Routes>
    </>
  );
}

function App() {
  return (
    <BrowserRouter>
      <Layout />
    </BrowserRouter>
  );
}

export default App;