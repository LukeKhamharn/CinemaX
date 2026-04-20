import { decodeJwt, decodeJwtFromToken } from './jwt';

export function getUserRole(): string[] | null {
    const payload = decodeJwt();
    return payload ? payload.roles : null;
}

export function getUserRoleFromToken(token: string): string[] | null {
    const payload = decodeJwtFromToken(token);
    return payload ? payload.roles : null;
}

export function isAdmin(): boolean {
    const roles = getUserRole();
    return roles ? roles.includes('ROLE_ADMIN') : false;
}

export function isAdminFromToken(token: string): boolean {
    const roles = getUserRoleFromToken(token);
    return roles ? roles.includes('ROLE_ADMIN') : false;
}