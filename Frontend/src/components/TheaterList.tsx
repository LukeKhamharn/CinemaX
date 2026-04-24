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
        setCurrentTheater(theaters.find(theater => theater.theater_id === id) || null);
    }

    return (
        <div className="list-container flex-vertical">
            {theaters.map(theater => (
                <div 
                    className={`list-card flex-vertical ${selectedTheaterId === theater.theater_id ? 'selected' : ''}`} 
                    key={theater.theater_id} onClick={() => handleTheaterSelect(theater.theater_id)}
                >
                    <h1>Theater Id: {theater.theater_id}</h1>
                    <div className="list-details flex-horizontal">
                        <p>Occupancy: {theater.occupancy},</p>
                        <p>3D: {theater.is_3d ? 'Yes' : 'No'}, </p>
                        <p>Fancy Sound: {theater.has_fancy_sound ? 'Yes' : 'No'}</p>
                    </div>
                </div>
            ))}
        </div>
    );
}