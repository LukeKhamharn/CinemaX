import { Navigate } from 'react-router-dom';
import { getUserRole } from '../../auth/auth';

export default function RequireClient({ children }: { children: React.ReactNode }) {
    const roles = getUserRole();
    if (!roles || !roles.includes('ROLE_CLIENT')) {
        return <Navigate to="/login" replace />;
    }
    return <>{children}</>;
}
