import { Link, Outlet, useNavigate } from 'react-router-dom';
import useAuth from '../hooks/useAuth';

const Layout = () => {
  const { logout, role } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  return (
    <div style={{ fontFamily: 'Arial, sans-serif', margin: '0 auto', maxWidth: '960px' }}>
      <header style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', padding: '16px 0' }}>
        <h1 style={{ margin: 0 }}>ENSET – Gestion des Salles et Examens</h1>
        <nav style={{ display: 'flex', gap: '12px', alignItems: 'center' }}>
          <Link to="/rooms">Salles</Link>
          <Link to="/exams">Examens</Link>
          {role === 'ADMIN' && <Link to="/assignments">Affectations</Link>}
          <button onClick={handleLogout}>Déconnexion</button>
        </nav>
      </header>
      <main>
        <Outlet />
      </main>
    </div>
  );
};

export default Layout;
