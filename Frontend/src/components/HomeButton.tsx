export default function HomeButton() {
    return (
        <div>
            <button className="absolute-top-left" onClick={() => window.location.href = '/'}>
                Home
            </button>
        </div>
    );
}