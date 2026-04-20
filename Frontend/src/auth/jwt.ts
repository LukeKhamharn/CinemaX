import { jwtDecode } from "jwt-decode";

export interface JwtPayload {
    sub: string; // Subject (email)
    roles: string[]; // User roles (e.g., ["admin"] or ["client"])
    iat: number; // Issued at (timestamp)
    exp: number; // Expiration time (timestamp)
}

export function decodeJwt(): JwtPayload | null {
    const token = localStorage.getItem('token');
    if (!token) {
        return null;
    }
    try{
        return jwtDecode<JwtPayload>(token);
    } catch (e) {
        console.error('Failed to decode JWT:', e);
        return null;
    }
}

export function decodeJwtFromToken(token: string): JwtPayload | null {
    if (!token) {
        return null;
    }
    try{
        return jwtDecode<JwtPayload>(token);
    } catch (e) {
        console.error('Failed to decode JWT:', e);
        return null;
    }
}