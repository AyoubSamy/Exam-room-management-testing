import { Navigate, Outlet } from 'react-router-dom';
import useAuth from '../hooks/useAuth';
import { UserRole } from '../context/AuthContext';

interface Props {
  allowedRoles?: Exclude<UserRole, null>[];
}

const ProtectedRoute = ({ allowedRoles }: Props) => {
  const { token, role } = useAuth();

  if (!token) {
    return <Navigate to="/login" replace />;
  }

  if (allowedRoles && role && !allowedRoles.includes(role)) {
    return <Navigate to="/rooms" replace />;
  }

  return <Outlet />;
};

export default ProtectedRoute;
