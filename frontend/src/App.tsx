import { Navigate, Route, Routes } from 'react-router-dom';
import LoginPage from './pages/LoginPage';
import RoomsPage from './pages/RoomsPage';
import ExamsPage from './pages/ExamsPage';
import AssignmentsPage from './pages/AssignmentsPage';
import ProtectedRoute from './components/ProtectedRoute';
import Layout from './components/Layout';

const App = () => {
  return (
    <Routes>
      <Route path="/login" element={<LoginPage />} />
      <Route element={<ProtectedRoute />}>
        <Route element={<Layout />}>
          <Route path="/rooms" element={<RoomsPage />} />
          <Route path="/exams" element={<ExamsPage />} />
          <Route element={<ProtectedRoute allowedRoles={['ADMIN']} />}>
            <Route path="/assignments" element={<AssignmentsPage />} />
          </Route>
        </Route>
      </Route>
      <Route path="/" element={<Navigate to="/rooms" replace />} />
      <Route path="*" element={<Navigate to="/rooms" replace />} />
    </Routes>
  );
};

export default App;
