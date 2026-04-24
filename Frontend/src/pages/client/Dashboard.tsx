import ClientMenuBar from '../../components/ClientMenuBar';
import { decodeJwt } from '../../auth/jwt';

export default function ClientDashboardPage() {
    const payload = decodeJwt();

    let welcomeMessage = 'Welcome!';
    if (payload) {
        welcomeMessage = `Welcome, ${payload.sub}!`;
    }

    return (
        <div>
            <ClientMenuBar />
            <div style={{ padding: '2rem' }}>
                <h1>{welcomeMessage}</h1>
                <p>Use the menu above to manage your account and book tickets.</p>
            </div>
        </div>
    );
}
