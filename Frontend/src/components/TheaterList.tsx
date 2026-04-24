import type { Theater } from '../types/theater';
import '../styles/components/ListComponent.css';

interface TheaterListProps {
    theaters: Theater[];
    setCurrentTheater: (theater: Theater | null) => void;
    selectedTheaterId: number | null;
    setSelectedTheaterId: (id: number | null) => void;
}

export default function TheaterList(props: TheaterListProps) {
    const { theaters, selectedTheaterId, setSelectedTheaterId, setCurrentTheater } = props;

    function handleTheaterSelect(id: number) {
        setSelectedTheaterId(id === selectedTheaterId ? null : id);
        setCurrentTheater(theaters.find(theater => theater.theaterId === id) || null);
    }

    return (
        <div className="list-container flex-vertical">
            {theaters.map((theater) => (
                <div 
                    className={`list-card flex-vertical ${selectedTheaterId === theater.theaterId ? 'selected' : ''}`} 
                    key={theater.theaterId}
                    onClick={() => handleTheaterSelect(theater.theaterId)}
                >
                    <h1>Theater Id: {theater.theaterId}</h1>
                    <div className="list-details flex-horizontal">
                        <p>Occupancy: {theater.occupancy},</p>
                        <p>3D: {theater.is3d ? <span role="img" aria-label="green check mark">✅</span> : <span role="img" aria-label="red x mark">❌</span>}, </p>
                        <p>Fancy Sound: {theater.hasFancySound ? <span role="img" aria-label="green check mark">✅</span> : <span role="img" aria-label="red x mark">❌</span>}</p>
                    </div>
                </div>
            ))}
        </div>
    );
}