import {Navigate, Outlet} from 'react-router-dom';
import { isAdmin } from '../../auth/auth';
import type { ReactNode } from 'react';

export default function RequireAdmin({ children }: { children?: ReactNode }) {
    if (!isAdmin()) {
        return <Navigate to="/admin/login" replace />;
    }

    return <>{children ?? <Outlet />}</>;
}