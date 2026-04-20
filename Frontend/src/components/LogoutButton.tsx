interface LogoutButtonProps {
    setHasToken: React.Dispatch<React.SetStateAction<boolean>>;
}

export default function LogoutButton({ setHasToken }: LogoutButtonProps){
    return (
        <div>
            <button onClick={() => {localStorage.removeItem('token'); setHasToken(false); window.location.href = '/';}}>
                Logout
            </button>
        </div>
    );
}